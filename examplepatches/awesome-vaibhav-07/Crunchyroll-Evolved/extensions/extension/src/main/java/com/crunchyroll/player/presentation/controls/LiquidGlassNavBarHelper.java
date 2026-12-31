package com.crunchyroll.player.presentation.controls;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Genuine Liquid Glass floating bottom navigation bar renderer and hooks for Crunchyroll v3.130.2.
 * Supports both XML View-based BaseBottomBarActivity (BottomNavigationBarLayout) and
 * Jetpack Compose MobileMainActivity (MobileBottomNavigation AndroidView backdrop).
 */
public class LiquidGlassNavBarHelper {
    private static final String TAG = "LiquidGlassNav";
    private static final String PREF_MOD_FILE = "liquid_glass_mod_prefs";
    private static final String KEY_LIQUID_GLASS_ENABLED = "liquid_glass_enabled";
    public static final int BRAND_ORANGE = 0xFFF47521;
    public static final int DEEP_BLACK = 0xFF080808;

    private static volatile Boolean sLiquidGlassEnabled = null;
    private static volatile float sCurrentAdaptiveLuma = 0.20f;
    private static WeakReference<LiquidGlassDockContainer> sActiveDockRef = new WeakReference<LiquidGlassDockContainer>(null);

    private static boolean isLensingStyle(int styleId) {
        return styleId == LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS
                || styleId == LiquidGlassNavBarStyle.STYLE_CLEAR_WATERDROP
                || styleId == LiquidGlassNavBarStyle.STYLE_IRIDESCENT_PRISM
                || styleId == LiquidGlassNavBarStyle.STYLE_JELLY_3D
                || styleId == LiquidGlassNavBarStyle.STYLE_RIBBED_FLUTED;
    }
    private static final List<WeakReference<LiquidGlassDockContainer>> sLiveDocks =
            new ArrayList<WeakReference<LiquidGlassDockContainer>>();
    private static WeakReference<ViewGroup> sActiveSearchRef = new WeakReference<ViewGroup>(null);

    private static void registerLiveDock(LiquidGlassDockContainer dock) {
        if (dock == null) return;
        sActiveDockRef = new WeakReference<LiquidGlassDockContainer>(dock);
        synchronized (sLiveDocks) {
            boolean found = false;
            for (int i = sLiveDocks.size() - 1; i >= 0; i--) {
                LiquidGlassDockContainer d = sLiveDocks.get(i).get();
                if (d == null) {
                    sLiveDocks.remove(i);
                } else if (d == dock) {
                    found = true;
                }
            }
            if (!found) {
                sLiveDocks.add(new WeakReference<LiquidGlassDockContainer>(dock));
            }
        }
    }

    private static void unregisterLiveDock(LiquidGlassDockContainer dock) {
        if (dock == null) return;
        synchronized (sLiveDocks) {
            for (int i = sLiveDocks.size() - 1; i >= 0; i--) {
                LiquidGlassDockContainer d = sLiveDocks.get(i).get();
                if (d == null || d == dock) {
                    sLiveDocks.remove(i);
                }
            }
        }
    }

    // Cross-activity capsule transition memory for *BottomBarActivity tab switches
    private static int sLastSelectedVisualIndex = -1;
    private static int sComposeLastSelectedIndex = -1;
    private static boolean sIsCapturingBackdrop = false;
    private static boolean sSynthesizingNavTap = false;

    private static void installSwipeWindowCallback(Activity activity, LiquidGlassDockContainer dock) {
        if (activity == null || dock == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        Window.Callback current = window.getCallback();
        if (current instanceof NavBarSwipeWindowCallback) {
            ((NavBarSwipeWindowCallback) current).setDock(dock);
            return;
        }
        if (current == null) return;
        window.setCallback(new NavBarSwipeWindowCallback(current, activity, dock));
    }

    private static final class NavBarSwipeWindowCallback implements Window.Callback {
        private final Window.Callback wrapped;
        private final WeakReference<Activity> activityRef;
        private WeakReference<LiquidGlassDockContainer> dockRef;

        private boolean tracking = false;
        private boolean dragging = false;
        private float downRawX = 0f;
        private float downRawY = 0f;
        private int startTab = 0;
        private int activePointerId = MotionEvent.INVALID_POINTER_ID;
        private VelocityTracker velocityTracker = null;
        private final int[] dockLoc = new int[2];

        NavBarSwipeWindowCallback(Window.Callback wrapped, Activity activity, LiquidGlassDockContainer dock) {
            this.wrapped = wrapped;
            this.activityRef = new WeakReference<Activity>(activity);
            this.dockRef = new WeakReference<LiquidGlassDockContainer>(dock);
        }

        void setDock(LiquidGlassDockContainer dock) {
            this.dockRef = new WeakReference<LiquidGlassDockContainer>(dock);
        }

        private void resetTracker() {
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
            tracking = false;
            dragging = false;
            activePointerId = MotionEvent.INVALID_POINTER_ID;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (sSynthesizingNavTap || ev == null) {
                return wrapped.dispatchTouchEvent(ev);
            }
            LiquidGlassDockContainer dock = dockRef != null ? dockRef.get() : null;
            if (dock == null) {
                dock = sActiveDockRef != null ? sActiveDockRef.get() : null;
            }
            if (dock == null || !dock.isShown() || !dock.isAttachedToWindow()
                    || dock.getWidth() <= 0 || dock.getHeight() <= 0
                    || !isLiquidGlassEnabledCached()
                    || !LiquidGlassFeatures.isNavFloatingBottomBar()) {
                if (tracking) {
                    resetTracker();
                }
                return wrapped.dispatchTouchEvent(ev);
            }

            int action = ev.getActionMasked();
            float rawX = ev.getRawX();
            float rawY = ev.getRawY();
            dock.getLocationOnScreen(dockLoc);
            float localX = rawX - dockLoc[0];
            float localY = rawY - dockLoc[1];

            if (action == MotionEvent.ACTION_DOWN) {
                resetTracker();
                float slopPad = dpf(dock.getContext(), 6f);
                if (localX >= -slopPad && localX <= dock.getWidth() + slopPad
                        && localY >= -slopPad && localY <= dock.getHeight() + slopPad) {
                    tracking = true;
                    dragging = false;
                    downRawX = rawX;
                    downRawY = rawY;
                    activePointerId = ev.getPointerId(0);
                    startTab = dock.getSelectedVisualIndex();
                    velocityTracker = VelocityTracker.obtain();
                    velocityTracker.addMovement(ev);
                    dock.onTouchPressDown(localX, localY);
                }
                return wrapped.dispatchTouchEvent(ev);
            }

            if (!tracking) {
                return wrapped.dispatchTouchEvent(ev);
            }

            if (velocityTracker != null) {
                velocityTracker.addMovement(ev);
            }

            if (action == MotionEvent.ACTION_MOVE) {
                dock.onTouchLightMove(localX, localY);
                float dx = rawX - downRawX;
                float dy = rawY - downRawY;
                int touchSlop = Math.max(dp(dock.getContext(), 8f),
                        ViewConfiguration.get(dock.getContext()).getScaledTouchSlop());

                if (!dragging) {
                    if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 0.72f) {
                        dragging = true;
                        // Cancel underlying Compose/View tap press so releasing doesn't click start tab
                        MotionEvent cancelEv = MotionEvent.obtain(
                                ev.getDownTime(),
                                ev.getEventTime(),
                                MotionEvent.ACTION_CANCEL,
                                ev.getX(),
                                ev.getY(),
                                0
                        );
                        try {
                            sSynthesizingNavTap = true;
                            wrapped.dispatchTouchEvent(cancelEv);
                        } finally {
                            sSynthesizingNavTap = false;
                            cancelEv.recycle();
                        }
                        dock.onDragStart(localX);
                        dock.onDragMove(localX, 0f);
                        return true;
                    } else if (Math.abs(dy) > touchSlop * 1.4f && Math.abs(dy) > Math.abs(dx)) {
                        // Vertical scroll gesture; release pill cleanly and yield
                        dock.onTouchPressUp();
                        resetTracker();
                        return wrapped.dispatchTouchEvent(ev);
                    }
                    return wrapped.dispatchTouchEvent(ev);
                } else {
                    float vx = 0f;
                    if (velocityTracker != null) {
                        velocityTracker.computeCurrentVelocity(1000);
                        vx = velocityTracker.getXVelocity(activePointerId);
                    }
                    dock.onDragMove(localX, vx);
                    return true;
                }
            }

            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (dragging) {
                    float vx = 0f;
                    if (velocityTracker != null) {
                        velocityTracker.computeCurrentVelocity(1000);
                        vx = velocityTracker.getXVelocity(activePointerId);
                    }
                    final int targetTab = dock.computeTargetTabOnRelease(localX, vx);
                    final Activity act = activityRef.get();
                    final LiquidGlassDockContainer targetDock = dock;
                    final boolean shouldSwitch = (action == MotionEvent.ACTION_UP);
                    resetTracker();
                    targetDock.onDragEnd(targetTab);
                    if (shouldSwitch && targetTab != startTab) {
                        MAIN_HANDLER.post(new Runnable() {
                            @Override
                            public void run() {
                                triggerTabSelection(act, targetDock, targetTab);
                            }
                        });
                    }
                    return true;
                } else {
                    dock.onTouchPressUp();
                    resetTracker();
                    return wrapped.dispatchTouchEvent(ev);
                }
            }

            return wrapped.dispatchTouchEvent(ev);
        }

        private void triggerTabSelection(Activity act, LiquidGlassDockContainer dock, int targetTab) {
            if (dock == null) return;
            try {
                if (dock.hostsViewTabs && dock.boundBottomBar != null) {
                    List<View> tabs = collectVisibleTabItems(dock.boundBottomBar);
                    if (targetTab >= 0 && targetTab < tabs.size()) {
                        tabs.get(targetTab).performClick();
                    }
                    return;
                }
                if (act == null || !dock.isShown()) return;
                float[] bounds = dock.computeTabSlotBounds(targetTab);
                if (bounds == null) return;
                int[] loc = new int[2];
                dock.getLocationInWindow(loc);
                float tapX = loc[0] + bounds[0];
                float tapY = loc[1] + dock.getHeight() * 0.5f;
                long now = SystemClock.uptimeMillis();
                MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, tapX, tapY, 0);
                MotionEvent up = MotionEvent.obtain(now, now + 24L, MotionEvent.ACTION_UP, tapX, tapY, 0);
                try {
                    sSynthesizingNavTap = true;
                    wrapped.dispatchTouchEvent(down);
                    wrapped.dispatchTouchEvent(up);
                } finally {
                    sSynthesizingNavTap = false;
                    down.recycle();
                    up.recycle();
                }
            } catch (Throwable t) {
                android.util.Log.w(TAG, "triggerTabSelection failed", t);
            }
        }

        @Override public boolean dispatchKeyEvent(KeyEvent event) { return wrapped.dispatchKeyEvent(event); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return wrapped.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return wrapped.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return wrapped.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return wrapped.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return wrapped.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return wrapped.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return wrapped.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return wrapped.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return wrapped.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { wrapped.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { wrapped.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { wrapped.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { wrapped.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { wrapped.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { wrapped.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return wrapped.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return wrapped.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return wrapped.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return wrapped.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { wrapped.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { wrapped.onActionModeFinished(mode); }
        @Override public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) { wrapped.onProvideKeyboardShortcuts(data, menu, deviceId); }
        @Override public void onPointerCaptureChanged(boolean hasCapture) { wrapped.onPointerCaptureChanged(hasCapture); }
    }

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    // ==========================================
    // Persistent Liquid Glass Enable / Disable State
    // ==========================================

    public static boolean isLiquidGlassEnabled(Context ctx) {
        if (sLiquidGlassEnabled != null) {
            return sLiquidGlassEnabled.booleanValue();
        }
        boolean val = true;
        if (ctx != null) {
            try {
                SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE);
                val = sp.getBoolean(KEY_LIQUID_GLASS_ENABLED, true);
                applyPosterGlowConfig(ctx);
            } catch (Throwable ignored) {}
        }
        sLiquidGlassEnabled = Boolean.valueOf(val);
        return val;
    }

    public static boolean isLiquidGlassEnabledCached() {
        Boolean b = sLiquidGlassEnabled;
        return b == null || b.booleanValue();
    }

    public static void setLiquidGlassEnabled(Context ctx, boolean enabled) {
        sLiquidGlassEnabled = Boolean.valueOf(enabled);
        if (ctx != null) {
            try {
                ctx.getApplicationContext()
                        .getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_LIQUID_GLASS_ENABLED, enabled)
                        .apply();
            } catch (Throwable ignored) {}
        }

        synchronized (sLiveDocks) {
            for (int i = sLiveDocks.size() - 1; i >= 0; i--) {
                LiquidGlassDockContainer d = sLiveDocks.get(i).get();
                if (d == null) {
                    sLiveDocks.remove(i);
                } else {
                    d.applyLiquidGlassMode(enabled);
                }
            }
        }
        LiquidGlassDockContainer activeDock = sActiveDockRef.get();
        if (activeDock != null) {
            activeDock.applyLiquidGlassMode(enabled);
        }
        ViewGroup activeSearch = sActiveSearchRef.get();
        if (activeSearch != null) {
            applySearchToolbarLiquidGlass(activeSearch);
        }
    }

    public static void notifyNavBarStyleChanged() {
        boolean notifiedAny = false;
        synchronized (sLiveDocks) {
            for (int i = sLiveDocks.size() - 1; i >= 0; i--) {
                LiquidGlassDockContainer d = sLiveDocks.get(i).get();
                if (d == null) {
                    sLiveDocks.remove(i);
                } else {
                    d.refreshGlassAppearance();
                    notifiedAny = true;
                }
            }
        }
        if (!notifiedAny) {
            LiquidGlassDockContainer activeDock = sActiveDockRef.get();
            if (activeDock != null) {
                activeDock.refreshGlassAppearance();
            }
        }
    }

    // ==========================================
    // Public Hooks for View-Based Navigation (br0/e & BottomNavigationBarLayout)
    // ==========================================

    public static void attachToBottomBarActivity(final Activity activity, final ViewGroup bottomBar) {
        if (!LiquidGlassFeatures.isNavFloatingBottomBar()) return;
        if (activity == null || bottomBar == null) return;
        LiquidGlassHelper.SHOW_MOD_CREDITS = LiquidGlassHelper.verifyCreditsIntegrity();
        try {
            if (bottomBar.getParent() instanceof LiquidGlassDockContainer) {
                return;
            }
            ViewParent parent = bottomBar.getParent();
            if (!(parent instanceof LinearLayout)) {
                return;
            }
            final LinearLayout mainColumn = (LinearLayout) parent;
            ViewParent outerParent = mainColumn.getParent();
            if (!(outerParent instanceof FrameLayout)) {
                return;
            }
            final FrameLayout outerRoot = (FrameLayout) outerParent;

            int barIndex = mainColumn.indexOfChild(bottomBar);
            // Hide the opaque hairline divider immediately above BottomNavigationBarLayout
            if (barIndex > 0) {
                View prevChild = mainColumn.getChildAt(barIndex - 1);
                if (prevChild != null && !prevChild.getClass().getSimpleName().contains("CastMiniController")) {
                    prevChild.setVisibility(View.GONE);
                }
            }

            // Locate CastMiniControllerLayout if present so it floats above our dock when visible
            final View castMini = findCastMiniController(mainColumn);

            // Detach BottomNavigationBarLayout from vertical LinearLayout so tab_container extends full-height behind the dock
            mainColumn.removeView(bottomBar);

            // Strip opaque background from BottomNavigationBarLayout and its inner LinearLayout
            bottomBar.setBackground(null);
            bottomBar.setPadding(0, 0, 0, 0);
            bottomBar.setClipToPadding(false);
            bottomBar.setClipChildren(false);
            // Prevent original ViewCompat bottom-nav inset listener on BottomNavigationBarLayout
            // from double-padding inside the 64dp floating dock.
            bottomBar.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    if (v.getPaddingLeft() != 0 || v.getPaddingTop() != 0
                            || v.getPaddingRight() != 0 || v.getPaddingBottom() != 0) {
                        v.setPadding(0, 0, 0, 0);
                    }
                    return insets;
                }
            });
            if (bottomBar.getChildCount() > 0 && bottomBar.getChildAt(0) instanceof ViewGroup) {
                ViewGroup inner = (ViewGroup) bottomBar.getChildAt(0);
                inner.setBackground(null);
                inner.setPadding(dp(inner.getContext(), 6), 0, dp(inner.getContext(), 6), 0);
                inner.setClipToPadding(false);
                inner.setClipChildren(false);
                if (inner instanceof LinearLayout) {
                    ((LinearLayout) inner).setGravity(Gravity.CENTER_VERTICAL);
                }
            }

            final LiquidGlassDockContainer dock = new LiquidGlassDockContainer(activity, mainColumn, true);
            dock.setId(View.generateViewId());
            registerLiveDock(dock);
            boolean glassOn = isLiquidGlassEnabled(activity);

            FrameLayout.LayoutParams dockLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(activity, glassOn ? 60 : 56)
            );
            dockLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            int sideMargin = glassOn ? computeDockHorizontalMargin(activity) : 0;
            dockLp.leftMargin = sideMargin;
            dockLp.rightMargin = sideMargin;
            dockLp.bottomMargin = glassOn ? dp(activity, 6) : 0;

            FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            barLp.gravity = Gravity.CENTER;
            dock.addView(bottomBar, barLp);
            dock.bindBottomNavigationBarLayout(bottomBar);

            // Insert dock right above mainColumn (under any ComposeView/Snackbar overlays if present)
            int mainIdx = outerRoot.indexOfChild(mainColumn);
            outerRoot.addView(dock, mainIdx + 1, dockLp);

            // Preserve gesture/navigation bar insets properly
            final Runnable applyDockInset = new Runnable() {
                @Override
                public void run() {
                    int bottomInset = extractBottomNavInset(dock, null);
                    boolean enabled = isLiquidGlassEnabled(dock.getContext());
                    ViewGroup.LayoutParams rawLp = dock.getLayoutParams();
                    if (rawLp instanceof FrameLayout.LayoutParams) {
                        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) rawLp;
                        int targetBottom = enabled ? (bottomInset + dp(dock.getContext(), 6)) : bottomInset;
                        int side = enabled ? computeDockHorizontalMargin(dock.getContext()) : 0;
                        int targetH = dp(dock.getContext(), enabled ? 60 : 56);
                        if (lp.bottomMargin != targetBottom || lp.leftMargin != side || lp.height != targetH) {
                            lp.bottomMargin = targetBottom;
                            lp.leftMargin = side;
                            lp.rightMargin = side;
                            lp.height = targetH;
                            dock.setLayoutParams(lp);
                        }
                    }
                    if (castMini != null) {
                        updateCastMiniMargin(castMini, bottomInset + dp(dock.getContext(), enabled ? 78 : 58));
                    }
                }
            };
            dock.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    int bottomInset = extractBottomNavInset(v, insets);
                    boolean enabled = isLiquidGlassEnabled(v.getContext());
                    ViewGroup.LayoutParams rawLp = v.getLayoutParams();
                    if (rawLp instanceof FrameLayout.LayoutParams) {
                        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) rawLp;
                        int targetBottom = enabled ? (bottomInset + dp(v.getContext(), 6)) : bottomInset;
                        int side = enabled ? computeDockHorizontalMargin(v.getContext()) : 0;
                        int targetH = dp(v.getContext(), enabled ? 60 : 56);
                        if (lp.bottomMargin != targetBottom || lp.leftMargin != side || lp.height != targetH) {
                            lp.bottomMargin = targetBottom;
                            lp.leftMargin = side;
                            lp.rightMargin = side;
                            lp.height = targetH;
                            v.setLayoutParams(lp);
                        }
                    }
                    if (castMini != null) {
                        updateCastMiniMargin(castMini, bottomInset + dp(v.getContext(), enabled ? 78 : 58));
                    }
                    return insets;
                }
            });
            dock.requestApplyInsets();
            dock.post(applyDockInset);

            // Style initial tabs immediately and schedule backdrop capture once laid out
            styleVisibleTabs(bottomBar, dock.getSelectedVisualIndex(), false);
            dock.scheduleSettleCaptures();
            attachToBottomBarActivity_hook(activity, outerRoot, mainColumn);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "attachToBottomBarActivity failed", t);
        }
    }

    private static WeakReference<View> homeChipsBarRef = new WeakReference<View>(null);

    private static void attachToBottomBarActivity_hook(final Activity activity, final FrameLayout outerRoot, final LinearLayout mainColumn) {
        try {
            // 1. Dark OLED / subtle top gradient background
            android.graphics.drawable.GradientDrawable oledBg = new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[] { 0xFF0A0E17, 0xFF000000, 0xFF000000 }
            );
            outerRoot.setBackground(oledBg);
            mainColumn.setBackgroundColor(Color.TRANSPARENT);

            final float d = activity.getResources().getDisplayMetrics().density;

            // 2. Netflix/Hotstar-style Top Gradient Scrim
            View topScrim = new View(activity);
            topScrim.setClickable(false);
            topScrim.setFocusable(false);
            android.graphics.drawable.GradientDrawable scrimBg = new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[] { 0xD9000000, 0x66000000, 0x00000000 }
            );
            topScrim.setBackground(scrimBg);
            FrameLayout.LayoutParams scrimLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.round(88f * d)
            );
            scrimLp.gravity = Gravity.TOP;
            outerRoot.addView(topScrim, scrimLp);

            // 3. Hotstar/Netflix-style Category Filter Chips Bar
            android.widget.HorizontalScrollView hsv = new android.widget.HorizontalScrollView(activity);
            hsv.setHorizontalScrollBarEnabled(false);
            hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            LinearLayout chipRow = new LinearLayout(activity);
            chipRow.setOrientation(LinearLayout.HORIZONTAL);
            chipRow.setGravity(Gravity.CENTER_VERTICAL);
            int hPad = Math.round(14f * d);
            chipRow.setPadding(hPad, 0, hPad, 0);

            final String[] labels = { "For You", "Series", "Movies", "Simulcasts", "My List" };
            final int[] targetTabs = { 0, 2, 2, 3, 1 };
            for (int i = 0; i < labels.length; i++) {
                final int idx = i;
                final int tabTarget = targetTabs[i];
                TextView chip = new TextView(activity);
                chip.setText(labels[i]);
                chip.setTextColor(i == 0 ? Color.BLACK : Color.WHITE);
                chip.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(null, android.graphics.Typeface.BOLD);
                chip.setPadding(Math.round(14f * d), Math.round(6f * d), Math.round(14f * d), Math.round(6f * d));

                android.graphics.drawable.GradientDrawable chipBg = new android.graphics.drawable.GradientDrawable();
                chipBg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
                chipBg.setCornerRadius(18f * d);
                if (i == 0) {
                    chipBg.setColor(Color.WHITE);
                } else {
                    chipBg.setColor(0x80121620); // 50% Liquid Glass
                    chipBg.setStroke(Math.max(1, Math.round(1f * d)), 0x50FFFFFF);
                }
                chip.setBackground(chipBg);

                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                if (i > 0) clp.leftMargin = Math.round(8f * d);
                chip.setLayoutParams(clp);
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                        if (tabTarget != 0) {
                            LiquidGlassDockContainer dock = findDockInActivity(activity);
                            if (dock != null && dock.boundBottomBar != null) {
                                List<View> tabs = collectVisibleTabItems(dock.boundBottomBar);
                                if (tabTarget < tabs.size()) {
                                    tabs.get(tabTarget).performClick();
                                }
                            }
                        }
                    }
                });
                chipRow.addView(chip);
            }
            hsv.addView(chipRow);

            FrameLayout.LayoutParams hsvLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.round(42f * d)
            );
            hsvLp.gravity = Gravity.TOP;
            hsvLp.topMargin = Math.round(54f * d);
            outerRoot.addView(hsv, hsvLp);
            homeChipsBarRef = new WeakReference<View>(hsv);
        } catch (Throwable ignored) {}
    }

    public static void onBottomBarTabSelected(Activity activity, int tabKey) {
        if (activity == null) return;
        try {
            View chips = homeChipsBarRef.get();
            if (chips != null) {
                chips.setVisibility(tabKey == 0 ? View.VISIBLE : View.GONE);
            }
            LiquidGlassDockContainer dock = findDockInActivity(activity);
            if (dock == null) return;
            ViewGroup bottomBar = dock.getBoundBottomBar();
            if (bottomBar == null) return;

            int visualIdx = resolveVisualIndexForTabKey(bottomBar, tabKey);
            if (visualIdx >= 0) {
                dock.animateToVisualIndex(visualIdx);
                styleVisibleTabs(bottomBar, visualIdx, true);
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "onBottomBarTabSelected failed", t);
        }
    }

    public static void onAccountAvatarUpdated(View tabItemView) {
        if (!LiquidGlassFeatures.isNavAccountAvatarStyle()) return;
        if (tabItemView == null) return;
        try {
            // Walk up to LiquidGlassDockContainer to check selection state and preserve full-color avatar
            ViewParent p = tabItemView.getParent();
            LiquidGlassDockContainer dock = null;
            ViewGroup bottomBar = null;
            while (p instanceof View) {
                if (p instanceof LiquidGlassDockContainer) {
                    dock = (LiquidGlassDockContainer) p;
                    break;
                }
                if (p.getClass().getName().endsWith("BottomNavigationBarLayout")) {
                    bottomBar = (ViewGroup) p;
                }
                p = p.getParent();
            }
            boolean selected = tabItemView.isSelected();
            if (dock != null && bottomBar != null) {
                List<View> visible = collectVisibleTabItems(bottomBar);
                int idx = visible.indexOf(tabItemView);
                if (idx >= 0) {
                    selected = (idx == dock.getSelectedVisualIndex());
                }
            }
            applyAccountTabStyle(tabItemView, selected);
        } catch (Throwable ignored) {}
    }

    // ==========================================
    // Public Hooks for Jetpack Compose (MobileBottomNavigation.kt)
    // ==========================================

    private static final int TAG_THREE_BTN_INSET_APPLIED = 0x7f0b7799;
    private static String sLastBackdropDiag = "";

    private static boolean isMainContentSibling(View candidate) {
        if (candidate == null || candidate.getVisibility() != View.VISIBLE) return false;
        int id = candidate.getId();
        if (id == 0x7f0b0725 || id == 0x7f0b07da) return true;
        return candidate.getClass().getName().contains("FragmentContainerView");
    }

    /**
     * Ensures the sibling FragmentContainerView in MobileMainActivity extends full-height
     * behind and below the floating Compose bottom bar instead of stopping at bottomBar.top.
     * Uses non-destructive layout-param updates (no View reparenting, safe for Compose).
     */
    private static void ensureComposeFullScreenBackdrop(LiquidGlassDockContainer dock) {
        if (!LiquidGlassFeatures.isNavFloatingBottomBar() || !isLiquidGlassEnabledCached()) return;
        if (dock == null || dock.hostsViewTabs) return;
        try {
            View cur = dock;
            View dockHost = null;
            View contentSibling = null;
            ViewGroup hostParent = null;

            int depth = 0;
            while (cur != null && cur.getParent() instanceof ViewGroup && depth < 14) {
                ViewGroup parent = (ViewGroup) cur.getParent();
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (child == cur) continue;
                    if (isMainContentSibling(child)) {
                        dockHost = cur;
                        contentSibling = child;
                        hostParent = parent;
                        break;
                    }
                }
                if (contentSibling != null) break;
                cur = parent;
                depth++;
            }

            if (contentSibling == null || dockHost == null || hostParent == null) {
                String sig = "NO_SIBLING|dockH=" + dock.getHeight() + "|src=" +
                        (dock.getBackdropSource() != null ? dock.getBackdropSource().getClass().getSimpleName() : "null");
                if (!sig.equals(sLastBackdropDiag)) {
                    sLastBackdropDiag = sig;
                    android.util.Log.i(TAG, "BackdropDiag: " + sig);
                }
                return;
            }

            String parentCls = hostParent.getClass().getName();
            boolean changed = false;

            if (parentCls.contains("ConstraintLayout")) {
                ViewGroup.LayoutParams rawLp = contentSibling.getLayoutParams();
                if (rawLp != null) {
                    int btt = getIntField(rawLp, "bottomToTop", -1);
                    int btb = getIntField(rawLp, "bottomToBottom", -1);
                    int bMargin = (rawLp instanceof ViewGroup.MarginLayoutParams)
                            ? ((ViewGroup.MarginLayoutParams) rawLp).bottomMargin : 0;
                    if (btt != -1 || btb != 0 || bMargin != 0) {
                        setIntField(rawLp, "bottomToTop", -1);
                        setIntField(rawLp, "bottomToBottom", 0);
                        if (rawLp instanceof ViewGroup.MarginLayoutParams) {
                            ((ViewGroup.MarginLayoutParams) rawLp).bottomMargin = 0;
                        }
                        contentSibling.setLayoutParams(rawLp);
                        changed = true;
                    }
                }
                if (hostParent.indexOfChild(dockHost) < hostParent.indexOfChild(contentSibling)) {
                    dockHost.bringToFront();
                    changed = true;
                }
            } else if (hostParent instanceof LinearLayout
                    && ((LinearLayout) hostParent).getOrientation() == LinearLayout.VERTICAL) {
                int hostH = dockHost.getHeight();
                if (hostH > 0) {
                    ViewGroup.LayoutParams dRaw = dockHost.getLayoutParams();
                    if (dRaw instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams dlp = (ViewGroup.MarginLayoutParams) dRaw;
                        int wantTop = -hostH;
                        if (dlp.topMargin != wantTop) {
                            dlp.topMargin = wantTop;
                            dockHost.setLayoutParams(dlp);
                            changed = true;
                        }
                    }
                    ViewGroup.LayoutParams cRaw = contentSibling.getLayoutParams();
                    if (cRaw instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams clp = (ViewGroup.MarginLayoutParams) cRaw;
                        if (clp.bottomMargin > 0) {
                            clp.bottomMargin = 0;
                            contentSibling.setLayoutParams(clp);
                            changed = true;
                        }
                    }
                    if (hostParent.indexOfChild(dockHost) < hostParent.indexOfChild(contentSibling)) {
                        dockHost.bringToFront();
                        changed = true;
                    }
                }
            } else if (hostParent instanceof android.widget.RelativeLayout) {
                ViewGroup.LayoutParams rawLp = contentSibling.getLayoutParams();
                if (rawLp instanceof android.widget.RelativeLayout.LayoutParams) {
                    android.widget.RelativeLayout.LayoutParams rlp =
                            (android.widget.RelativeLayout.LayoutParams) rawLp;
                    int[] rules = rlp.getRules();
                    if (rules[android.widget.RelativeLayout.ABOVE] != 0
                            || rules[android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM] == 0
                            || rlp.bottomMargin != 0) {
                        rlp.removeRule(android.widget.RelativeLayout.ABOVE);
                        rlp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM);
                        rlp.bottomMargin = 0;
                        contentSibling.setLayoutParams(rlp);
                        changed = true;
                    }
                }
                if (hostParent.indexOfChild(dockHost) < hostParent.indexOfChild(contentSibling)) {
                    dockHost.bringToFront();
                    changed = true;
                }
            } else {
                // FrameLayout / CoordinatorLayout / custom overlay container
                ViewGroup.LayoutParams rawLp = contentSibling.getLayoutParams();
                if (rawLp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) rawLp;
                    if (mlp.bottomMargin > 0) {
                        mlp.bottomMargin = 0;
                        contentSibling.setLayoutParams(mlp);
                        changed = true;
                    }
                }
                if (hostParent.indexOfChild(dockHost) < hostParent.indexOfChild(contentSibling)) {
                    dockHost.bringToFront();
                    changed = true;
                }
            }

            if (dock.getBackdropSource() != contentSibling) {
                dock.attachBackdropSource(contentSibling);
                changed = true;
            } else if (changed) {
                dock.backdropDirty = true;
                dock.postInvalidateOnAnimation();
            }

            String sig = "parent=" + hostParent.getClass().getSimpleName()
                    + "|content=" + contentSibling.getClass().getSimpleName()
                    + "|pH=" + hostParent.getHeight()
                    + "|cH=" + contentSibling.getHeight()
                    + "|cB=" + contentSibling.getBottom()
                    + "|dH=" + dockHost.getHeight()
                    + "|dockH=" + dock.getHeight()
                    + "|changed=" + changed;
            if (!sig.equals(sLastBackdropDiag)) {
                sLastBackdropDiag = sig;
                android.util.Log.i(TAG, "BackdropDiag: " + sig);
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "ensureComposeFullScreenBackdrop failed", t);
        }
    }

    public static View createComposeBackdropView(Context context) {
        try {
            if (!LiquidGlassFeatures.isNavFloatingBottomBar()) {
                final View plain = new View(context);
                if (LiquidGlassFeatures.isNavThreeButtonFix()) {
                    plain.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                        @Override
                        public void onViewAttachedToWindow(View v) {
                            ensureComposeThreeButtonNavInset(v);
                        }

                        @Override
                        public void onViewDetachedFromWindow(View v) {}
                    });
                    plain.post(new Runnable() {
                        @Override
                        public void run() {
                            ensureComposeThreeButtonNavInset(plain);
                        }
                    });
                }
                return plain;
            }
            isLiquidGlassEnabled(context);
            final LiquidGlassDockContainer dock = new LiquidGlassDockContainer(context, null, false);
            dock.setTag("LiquidGlassComposeBackdrop");
            registerLiveDock(dock);
            dock.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    ensureComposeThreeButtonNavInset(v);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {}
            });
            dock.post(new Runnable() {
                @Override
                public void run() {
                    ensureComposeThreeButtonNavInset(dock);
                }
            });
            return dock;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "createComposeBackdropView failed", t);
            return new View(context);
        }
    }

    public static void updateComposeBackdropView(View view, int selectedIndex, int tabCount) {
        if (!(view instanceof LiquidGlassDockContainer)) return;
        LiquidGlassDockContainer dock = (LiquidGlassDockContainer) view;
        try {
            ensureComposeThreeButtonNavInset(dock);
            ensureComposeFullScreenBackdrop(dock);
            if (dock.getBackdropSource() == null) {
                View source = findComposeBackdropSource(dock);
                if (source != null) {
                    dock.attachBackdropSource(source);
                }
            }
            dock.setComposeTabCount(Math.max(1, tabCount));
            if (selectedIndex >= 0) {
                if (sComposeLastSelectedIndex < 0) {
                    sComposeLastSelectedIndex = selectedIndex;
                    dock.snapToVisualIndex(selectedIndex);
                } else if (selectedIndex != sComposeLastSelectedIndex || dock.getSelectedVisualIndex() != selectedIndex) {
                    sComposeLastSelectedIndex = selectedIndex;
                    if (!dock.isDraggingOrSettlingTo(selectedIndex)) {
                        dock.animateToVisualIndex(selectedIndex);
                    }
                }
            }
            installSwipeWindowCallback(findActivityFromContext(dock.getContext()), dock);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "updateComposeBackdropView failed", t);
        }
    }

    private static Activity findActivityFromContext(Context ctx) {
        while (ctx instanceof android.content.ContextWrapper) {
            if (ctx instanceof Activity) {
                return (Activity) ctx;
            }
            ctx = ((android.content.ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    private static boolean isThreeButtonOrTwoButtonNav(Context ctx, int bottomInsetPx) {
        if (ctx == null) return false;
        try {
            int mode = android.provider.Settings.Secure.getInt(
                    ctx.getContentResolver(), "navigation_mode", -1);
            if (mode == 0 || mode == 1) {
                return true;
            }
            if (mode == 2) {
                return false;
            }
        } catch (Throwable ignored) {}
        return bottomInsetPx >= dp(ctx, 32);
    }

    private static WindowInsets applyThreeButtonInsetToContent(View content, Activity activity, WindowInsets insets) {
        if (!LiquidGlassFeatures.isNavThreeButtonFix()) return insets;
        if (content == null) return insets;
        Context ctx = content.getContext();
        int rawInset = extractBottomNavInset(content, insets);
        boolean isButtonNav = isThreeButtonOrTwoButtonNav(ctx, rawInset);
        int targetBottom = isButtonNav ? rawInset : 0;
        boolean landscapeSideNav = false;

        // If landscape and nav bar is on the side (insets.bottom == 0), do not force bottom padding
        if (insets != null && Build.VERSION.SDK_INT >= 30) {
            try {
                int liveBottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                int cfgOrient = ctx.getResources().getConfiguration().orientation;
                if (cfgOrient == android.content.res.Configuration.ORIENTATION_LANDSCAPE && liveBottom == 0) {
                    targetBottom = 0;
                    landscapeSideNav = true;
                }
            } catch (Throwable ignored) {}
        }

        if (content.getPaddingBottom() != targetBottom) {
            content.setPadding(
                    content.getPaddingLeft(),
                    content.getPaddingTop(),
                    content.getPaddingRight(),
                    targetBottom
            );
        }
        if (targetBottom > 0) {
            content.setBackgroundColor(Color.BLACK);
            content.setTag(TAG_THREE_BTN_INSET_APPLIED, Integer.valueOf(targetBottom));
            if (activity != null && activity.getWindow() != null) {
                try {
                    activity.getWindow().setNavigationBarColor(Color.BLACK);
                    if (Build.VERSION.SDK_INT >= 29) {
                        activity.getWindow().setNavigationBarContrastEnforced(false);
                    }
                } catch (Throwable ignored) {}
            }
        } else {
            content.setTag(TAG_THREE_BTN_INSET_APPLIED, Integer.valueOf(0));
        }

        // Prevent DOUBLE bottom inset in Compose (lt0/d0 Spacer reads WindowInsets.navigationBars):
        // - 3-button / 2-button nav: consume navigationBars.bottom to 0 because content.paddingBottom already reserves it.
        // - Gesture nav (Liquid Glass ON): cap excessive navigationBars.bottom at 8dp so the pill hugs the gesture handle cleanly.
        if (insets == null || landscapeSideNav) return insets;
        int maxChildBottom = -1;
        if (targetBottom > 0) {
            maxChildBottom = 0;
        } else if (!isButtonNav && isLiquidGlassEnabledCached()) {
            maxChildBottom = dp(ctx, 8);
        }
        if (maxChildBottom < 0) return insets;

        try {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets nav = insets.getInsets(WindowInsets.Type.navigationBars());
                android.graphics.Insets navIgn = insets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars());
                int newNavB = Math.min(nav.bottom, maxChildBottom);
                int newNavIgnB = Math.min(navIgn.bottom, maxChildBottom);
                if (newNavB != nav.bottom || newNavIgnB != navIgn.bottom) {
                    return new WindowInsets.Builder(insets)
                            .setInsets(WindowInsets.Type.navigationBars(),
                                    android.graphics.Insets.of(nav.left, nav.top, nav.right, newNavB))
                            .setInsetsIgnoringVisibility(WindowInsets.Type.navigationBars(),
                                    android.graphics.Insets.of(navIgn.left, navIgn.top, navIgn.right, newNavIgnB))
                            .build();
                }
            } else {
                int curB = insets.getSystemWindowInsetBottom();
                int newB = Math.min(curB, maxChildBottom);
                if (newB != curB) {
                    return insets.replaceSystemWindowInsets(
                            insets.getSystemWindowInsetLeft(),
                            insets.getSystemWindowInsetTop(),
                            insets.getSystemWindowInsetRight(),
                            newB
                    );
                }
            }
        } catch (Throwable ignored) {}
        return insets;
    }

    private static void ensureComposeThreeButtonNavInset(View dock) {
        if (!LiquidGlassFeatures.isNavThreeButtonFix()) return;
        if (dock == null) return;
        try {
            View root = dock.getRootView();
            if (root == null) return;
            final View content = root.findViewById(android.R.id.content);
            if (content == null) return;
            final Activity activity = findActivityFromContext(dock.getContext());

            // Always apply immediately in case insets were already dispatched
            applyThreeButtonInsetToContent(content, activity, content.getRootWindowInsets());

            // Register listener once per content view so orientation/fullscreen/mode changes update live
            if (content.getTag(TAG_THREE_BTN_INSET_APPLIED + 1) == null) {
                content.setTag(TAG_THREE_BTN_INSET_APPLIED + 1, Boolean.TRUE);
                content.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                        return applyThreeButtonInsetToContent(v, activity, insets);
                    }
                });
                content.requestApplyInsets();
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "ensureComposeThreeButtonNavInset failed", t);
        }
    }

    public static int resolveComposeSelectedIndex(Object selectedTab, Iterable<?> tabs) {
        if (selectedTab == null || tabs == null) return 0;
        int i = 0;
        for (Object item : tabs) {
            if (item == selectedTab || (selectedTab != null && selectedTab.equals(item))) {
                return i;
            }
            i++;
        }
        return 0;
    }

    public static int resolveComposeTabCount(Iterable<?> tabs) {
        if (tabs == null) return 5;
        if (tabs instanceof java.util.Collection) {
            int n = ((java.util.Collection<?>) tabs).size();
            return n > 0 ? n : 5;
        }
        int i = 0;
        for (Object ignored : tabs) {
            i++;
        }
        return i > 0 ? i : 5;
    }

    // ==========================================
    // Public Hook for Search Bar (SearchToolbarLayout)
    // ==========================================

    private static final int SEARCH_STYLED_TAG_KEY = 0x7f0b7711;

    public static void attachToSearchToolbar(final ViewGroup toolbar) {
        if (!LiquidGlassFeatures.isNavSearchToolbarGlass()) return;
        if (toolbar == null) return;
        try {
            Runnable applyTask = new Runnable() {
                @Override
                public void run() {
                    applySearchToolbarLiquidGlass(toolbar);
                }
            };
            toolbar.post(applyTask);
            toolbar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    applySearchToolbarLiquidGlass(toolbar);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {}
            });
        } catch (Throwable t) {
            android.util.Log.w(TAG, "attachToSearchToolbar failed", t);
        }
    }

    private static void applySearchToolbarLiquidGlass(final ViewGroup toolbar) {
        if (toolbar == null) return;
        try {
            sActiveSearchRef = new WeakReference<ViewGroup>(toolbar);
            Context ctx = toolbar.getContext();
            loadSearchBorderConfig(ctx);
            boolean glassOn = isLiquidGlassEnabled(ctx);
            boolean firstRun = !Boolean.TRUE.equals(toolbar.getTag(SEARCH_STYLED_TAG_KEY));
            toolbar.setTag(SEARCH_STYLED_TAG_KEY, Boolean.TRUE);

            // Clear flat grey AppBarLayout / header container color when floating pill is enabled
            ViewParent parent = toolbar.getParent();
            if (glassOn && parent instanceof View) {
                View pView = (View) parent;
                String pName = pView.getClass().getName();
                boolean isHeaderBar = pName.contains("AppBarLayout") || pName.contains("Toolbar");
                if (!isHeaderBar && pView.getId() != android.R.id.content && pView.getBackground() instanceof ColorDrawable) {
                    int c = ((ColorDrawable) pView.getBackground()).getColor();
                    int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
                    if (Color.alpha(c) > 200 && r >= 26 && r <= 65 && g >= 26 && g <= 65 && b >= 28 && b <= 72) {
                        isHeaderBar = true;
                    }
                }
                if (isHeaderBar) {
                    pView.setBackground(null);
                    pView.setElevation(0f);
                    if (Build.VERSION.SDK_INT >= 21) {
                        pView.setStateListAnimator(null);
                    }
                }
            }

            ViewGroup.LayoutParams rawLp = toolbar.getLayoutParams();
            if (rawLp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) rawLp;
                int targetSide = glassOn ? dp(ctx, 12) : 0;
                int targetVGap = glassOn ? dp(ctx, 6) : 0;
                int targetH = dp(ctx, glassOn ? 50 : 56);
                if (firstRun || lp.leftMargin != targetSide || lp.height != targetH) {
                    lp.leftMargin = targetSide;
                    lp.rightMargin = targetSide;
                    if (firstRun) {
                        lp.topMargin = lp.topMargin + targetVGap;
                        lp.bottomMargin = lp.bottomMargin + targetVGap;
                    } else {
                        lp.topMargin = targetVGap;
                        lp.bottomMargin = targetVGap;
                    }
                    lp.height = targetH;
                    toolbar.setLayoutParams(lp);
                }
            }
            toolbar.setMinimumHeight(dp(ctx, glassOn ? 50 : 56));
            toolbar.setPadding(dp(ctx, glassOn ? 4 : 0), 0, dp(ctx, glassOn ? 10 : 0), 0);
            toolbar.setElevation(glassOn ? dpf(ctx, 12f) : 0f);
            toolbar.setClipToPadding(!glassOn);
            toolbar.setClipChildren(!glassOn);

            if (glassOn) {
                toolbar.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        int w = view.getWidth();
                        int h = view.getHeight();
                        if (w > 0 && h > 0) {
                            outline.setRoundRect(0, 0, w, h, h * 0.5f);
                        }
                    }
                });
                toolbar.setClipToOutline(false);

                final LiquidGlassSearchDrawable glassDrawable;
                Drawable currentBg = toolbar.getBackground();
                if (currentBg instanceof LiquidGlassSearchDrawable) {
                    glassDrawable = (LiquidGlassSearchDrawable) currentBg;
                } else {
                    glassDrawable = new LiquidGlassSearchDrawable(toolbar);
                    toolbar.setBackground(glassDrawable);
                }

                List<EditText> edits = new ArrayList<EditText>();
                collectViewsByType(toolbar, EditText.class, edits);
                for (EditText et : edits) {
                    et.setBackground(null);
                    et.setTextColor(0xFFFFFFFF);
                    et.setHintTextColor(0x9CFFFFFF);
                    et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
                    et.setPadding(dp(ctx, 2), dp(ctx, 6), dp(ctx, 6), dp(ctx, 6));
                    if (firstRun) {
                        final View.OnFocusChangeListener prevListener = et.getOnFocusChangeListener();
                        et.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                            @Override
                            public void onFocusChange(View v, boolean hasFocus) {
                                glassDrawable.setFocusedState(hasFocus);
                                if (prevListener != null) {
                                    prevListener.onFocusChange(v, hasFocus);
                                }
                            }
                        });
                        glassDrawable.setFocusedState(et.hasFocus());
                    }
                }
            } else {
                toolbar.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
                toolbar.setBackground(new ColorDrawable(0xFF23252B));
                List<EditText> edits = new ArrayList<EditText>();
                collectViewsByType(toolbar, EditText.class, edits);
                for (EditText et : edits) {
                    et.setBackground(null);
                    et.setTextColor(0xFFFFFFFF);
                    et.setHintTextColor(0x8AFFFFFF);
                }
            }

            List<ImageView> icons = new ArrayList<ImageView>();
            collectViewsByType(toolbar, ImageView.class, icons);
            for (ImageView iv : icons) {
                int tint = glassOn ? 0xF5FFF1E6 : 0xF2FFFFFF;
                iv.setColorFilter(tint, PorterDuff.Mode.SRC_IN);
                iv.setImageTintList(ColorStateList.valueOf(tint));
            }

            if (glassOn) {
                watchAndStyleRecentSearches(toolbar);
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "applySearchToolbarLiquidGlass failed", t);
        }
    }

    private static final int RECENT_ROOT_TAG_KEY = 0x7f0b7712;
    private static final int RECENT_RV_TAG_KEY = 0x7f0b7713;
    private static final int RECENT_ITEM_TAG_KEY = 0x7f0b7714;
    private static final int RECENT_CLEAR_TAG_KEY = 0x7f0b7715;
    private static final int RECENT_RV_ID = 0x7f0b0915;
    private static final int RECENT_CLEAR_ID = 0x7f0b0215;
    private static final int RECENT_TITLE_ID = 0x7f0b0913;
    private static final int RECENT_REMOVE_ID = 0x7f0b091a;

    private static void watchAndStyleRecentSearches(final ViewGroup toolbar) {
        if (toolbar == null) return;
        try {
            final View root = toolbar.getRootView();
            if (!(root instanceof ViewGroup)) return;
            styleRecentSearchesInTree(root);
            if (!Boolean.TRUE.equals(root.getTag(RECENT_ROOT_TAG_KEY))) {
                root.setTag(RECENT_ROOT_TAG_KEY, Boolean.TRUE);
                final ViewTreeObserver vto = root.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override
                        public void onGlobalLayout() {
                            if (!isLiquidGlassEnabledCached()) return;
                            ViewGroup active = (sActiveSearchRef != null) ? sActiveSearchRef.get() : null;
                            if (active == null || !active.isAttachedToWindow()) return;
                            styleRecentSearchesInTree(root);
                        }
                    });
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void styleRecentSearchesInTree(View node) {
        if (node == null) return;
        String cls = node.getClass().getName();
        if (cls.contains("RecentSearchesLayout")) {
            styleRecentSearchesLayout((ViewGroup) node);
            return;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleRecentSearchesInTree(vg.getChildAt(i));
            }
        }
    }

    private static void styleRecentSearchesLayout(final ViewGroup layout) {
        if (layout == null) return;
        final Context ctx = layout.getContext();
        if (ctx == null) return;
        try {
            layout.setBackgroundColor(Color.TRANSPARENT);
            layout.setClipChildren(false);
            layout.setClipToPadding(false);

            View clearView = layout.findViewById(RECENT_CLEAR_ID);
            if (clearView instanceof TextView) {
                TextView clearBtn = (TextView) clearView;
                int sColor = getSearchBorderColorCached();
                int sInt = getSearchBorderIntensityCached();
                float sFactor = Math.max(0f, Math.min(1f, sInt / 100f));
                String cTag = sColor + ":" + sInt;
                if (!cTag.equals(clearView.getTag(RECENT_CLEAR_TAG_KEY))) {
                    clearView.setTag(RECENT_CLEAR_TAG_KEY, cTag);
                    int textCol = (sInt > 0)
                            ? (0xFF000000 | blendColors(sColor, 0xFFFFFF, 0.20f))
                            : 0xFFE6E8EC;
                    clearBtn.setTextColor(textCol);
                    clearBtn.setAllCaps(false);
                    clearBtn.setTypeface(clearBtn.getTypeface(), Typeface.BOLD);
                    clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    clearBtn.setPadding(dp(ctx, 12), dp(ctx, 5), dp(ctx, 12), dp(ctx, 5));
                    GradientDrawable clearPill = new GradientDrawable();
                    clearPill.setShape(GradientDrawable.RECTANGLE);
                    clearPill.setCornerRadius(dpf(ctx, 14f));
                    clearPill.setColor(withAlphaRgb(sColor, Math.round(0x22 * sFactor)));
                    clearPill.setStroke(Math.max(1, dp(ctx, 0.9f)), withAlphaRgb(sColor, Math.round(0x8A * sFactor)));
                    GradientDrawable clearMask = new GradientDrawable();
                    clearMask.setShape(GradientDrawable.RECTANGLE);
                    clearMask.setCornerRadius(dpf(ctx, 14f));
                    clearMask.setColor(0xFFFFFFFF);
                    clearBtn.setBackground(new android.graphics.drawable.RippleDrawable(
                            ColorStateList.valueOf(withAlphaRgb(sColor, 0x30)), clearPill, clearMask));
                }
            }

            View rvObj = layout.findViewById(RECENT_RV_ID);
            if (rvObj instanceof ViewGroup) {
                final ViewGroup rv = (ViewGroup) rvObj;
                rv.setBackgroundColor(Color.TRANSPARENT);
                rv.setClipToPadding(false);
                rv.setClipChildren(false);
                if (!Boolean.TRUE.equals(rv.getTag(RECENT_RV_TAG_KEY))) {
                    rv.setTag(RECENT_RV_TAG_KEY, Boolean.TRUE);
                    rv.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                        @Override
                        public void onChildViewAdded(View parent, View child) {
                            if (isLiquidGlassEnabledCached()) {
                                styleRecentSearchItem(ctx, child);
                            }
                        }

                        @Override
                        public void onChildViewRemoved(View parent, View child) {}
                    });
                    rv.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                        @Override
                        public boolean onPreDraw() {
                            if (!isLiquidGlassEnabledCached()) return true;
                            for (int i = 0; i < rv.getChildCount(); i++) {
                                View c = rv.getChildAt(i);
                                if (!(c.getBackground() instanceof android.graphics.drawable.RippleDrawable)
                                        || !Boolean.TRUE.equals(c.getTag(RECENT_ITEM_TAG_KEY))) {
                                    styleRecentSearchItem(ctx, c);
                                }
                            }
                            return true;
                        }
                    });
                }
                for (int i = 0; i < rv.getChildCount(); i++) {
                    styleRecentSearchItem(ctx, rv.getChildAt(i));
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void styleRecentSearchItem(Context ctx, View itemView) {
        if (itemView == null || ctx == null) return;
        try {
            int sColor = getSearchBorderColorCached();
            int sInt = getSearchBorderIntensityCached();
            float sFactor = Math.max(0f, Math.min(1f, sInt / 100f));
            float radius = dpf(ctx, 18f);
            LiquidGlassRecentChipDrawable chipBg = new LiquidGlassRecentChipDrawable(ctx, radius);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadius(radius);
            mask.setColor(0xFFFFFFFF);
            itemView.setBackground(new android.graphics.drawable.RippleDrawable(
                    ColorStateList.valueOf(withAlphaRgb(sColor, 0x2A)), chipBg, mask));
            itemView.setPadding(dp(ctx, 12), dp(ctx, 6), dp(ctx, 6), dp(ctx, 6));
            itemView.setMinimumHeight(dp(ctx, 42));
            if (Build.VERSION.SDK_INT >= 21) {
                itemView.setClipToOutline(false);
            }

            if (itemView instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) itemView;
                vg.setClipChildren(false);
                vg.setClipToPadding(false);
                if (vg instanceof LinearLayout) {
                    ((LinearLayout) vg).setGravity(Gravity.CENTER_VERTICAL);
                }
                clearRecentItemInnerViews(ctx, vg);
            }

            View titleView = itemView.findViewById(RECENT_TITLE_ID);
            if (titleView instanceof TextView) {
                TextView tv = (TextView) titleView;
                tv.setBackgroundColor(Color.TRANSPARENT);
                tv.setTextColor(0xFFF5F7FA);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                tv.setGravity(Gravity.CENTER_VERTICAL);
                tv.setPadding(dp(ctx, 2), dp(ctx, 4), dp(ctx, 8), dp(ctx, 4));
                RecentClockDrawable clock = new RecentClockDrawable(ctx);
                int iconPx = dp(ctx, 16);
                clock.setBounds(0, 0, iconPx, iconPx);
                tv.setCompoundDrawablesRelative(clock, null, null, null);
                tv.setCompoundDrawablePadding(dp(ctx, 9));
            }

            View removeView = itemView.findViewById(RECENT_REMOVE_ID);
            if (removeView != null) {
                int btnPx = dp(ctx, 28);
                ViewGroup.LayoutParams rlp = removeView.getLayoutParams();
                if (rlp != null) {
                    rlp.width = btnPx;
                    rlp.height = btnPx;
                    if (rlp instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) rlp;
                        mlp.leftMargin = dp(ctx, 4);
                        mlp.rightMargin = dp(ctx, 2);
                    }
                    removeView.setLayoutParams(rlp);
                }
                int pad = dp(ctx, 6);
                removeView.setPadding(pad, pad, pad, pad);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(0x1EFFFFFF);
                circle.setStroke(Math.max(1, dp(ctx, 0.8f)), withAlphaRgb(sColor, Math.round(0x66 * sFactor)));
                GradientDrawable circleMask = new GradientDrawable();
                circleMask.setShape(GradientDrawable.OVAL);
                circleMask.setColor(0xFFFFFFFF);
                removeView.setBackground(new android.graphics.drawable.RippleDrawable(
                        ColorStateList.valueOf(withAlphaRgb(sColor, 0x38)), circle, circleMask));
                if (removeView instanceof ImageView) {
                    ImageView iv = (ImageView) removeView;
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    iv.setColorFilter(0xE8F5F7FA, PorterDuff.Mode.SRC_IN);
                    iv.setImageTintList(ColorStateList.valueOf(0xE8F5F7FA));
                }
            }
            itemView.setTag(RECENT_ITEM_TAG_KEY, Boolean.TRUE);
        } catch (Throwable ignored) {}
    }

    private static void clearRecentItemInnerViews(Context ctx, ViewGroup root) {
        int maxDivW = dp(ctx, 3f);
        for (int i = 0; i < root.getChildCount(); i++) {
            View c = root.getChildAt(i);
            int id = c.getId();
            if (id == RECENT_REMOVE_ID) continue;
            if (id == RECENT_TITLE_ID) {
                c.setBackgroundColor(Color.TRANSPARENT);
                continue;
            }
            // Hide legacy vertical divider bar separating query text and remove X button
            ViewGroup.LayoutParams lp = c.getLayoutParams();
            int w = (lp != null && lp.width > 0) ? lp.width : c.getWidth();
            if (!(c instanceof TextView) && !(c instanceof ImageView) && !(c instanceof ViewGroup)) {
                if (w > 0 && w <= maxDivW) {
                    c.setVisibility(View.GONE);
                    continue;
                }
                c.setBackgroundColor(Color.TRANSPARENT);
                continue;
            }
            if (c instanceof ViewGroup) {
                c.setBackgroundColor(Color.TRANSPARENT);
                clearRecentItemInnerViews(ctx, (ViewGroup) c);
            }
        }
    }

    // ==========================================
    // Account Page "MOD Settings" & "Mod by Awesome VAIBHAV"
    // ==========================================

    public static void toggleLiquidGlassFromUi(final Context ctx, boolean enabled) {
        if (ctx == null) return;
        try {
            setLiquidGlassEnabled(ctx, enabled);
            Toast.makeText(
                    ctx,
                    enabled ? "Liquid Glass Style: ON" : "Liquid Glass Style: OFF",
                    Toast.LENGTH_SHORT
            ).show();
            scheduleActivityRecreate(ctx);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "toggleLiquidGlassFromUi failed", t);
        }
    }

    public static void scheduleActivityRecreate(Context ctx) {
        final Activity act = findActivity(ctx);
        if (act == null || act.isFinishing()) return;
        MAIN_HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!act.isFinishing() && !act.isDestroyed()) {
                        act.recreate();
                    }
                } catch (Throwable ignored) {}
            }
        }, 110L);
    }

    public static Activity findActivity(Context ctx) {
        Context cur = ctx;
        int depth = 0;
        while (cur instanceof android.content.ContextWrapper && depth < 12) {
            if (cur instanceof Activity) return (Activity) cur;
            cur = ((android.content.ContextWrapper) cur).getBaseContext();
            depth++;
        }
        return null;
    }

    public static Drawable createSparkleIconDrawable(final Context ctx, int sizeDp, final int color) {
        final int sizePx = dp(ctx, sizeDp);
        return new Drawable() {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override
            public void draw(Canvas c) {
                android.graphics.Rect b = getBounds();
                float w = b.width() > 0 ? b.width() : sizePx;
                float h = b.height() > 0 ? b.height() : sizePx;
                float cx = b.left + w * 0.45f;
                float cy = b.top + h * 0.54f;
                float r = Math.min(w, h) * 0.34f;
                p.setColor(color);
                p.setStyle(Paint.Style.FILL);
                Path main = new Path();
                main.moveTo(cx, cy - r);
                main.quadTo(cx, cy, cx + r, cy);
                main.quadTo(cx, cy, cx, cy + r);
                main.quadTo(cx, cy, cx - r, cy);
                main.quadTo(cx, cy, cx, cy - r);
                main.close();
                c.drawPath(main, p);

                float sx = b.left + w * 0.78f;
                float sy = b.top + h * 0.24f;
                float sr = Math.min(w, h) * 0.13f;
                Path small = new Path();
                small.moveTo(sx, sy - sr);
                small.quadTo(sx, sy, sx + sr, sy);
                small.quadTo(sx, sy, sx, sy + sr);
                small.quadTo(sx, sy, sx - sr, sy);
                small.quadTo(sx, sy, sx, sy - sr);
                small.close();
                c.drawPath(small, p);
            }
            @Override public int getIntrinsicWidth() { return sizePx; }
            @Override public int getIntrinsicHeight() { return sizePx; }
            @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    public static View createAccountModCreditsView(final Context ctx) {
        if (ctx != null) {
            applyPosterGlowConfig(ctx);
        }
        android.widget.LinearLayout wrapper = new android.widget.LinearLayout(ctx);
        wrapper.setOrientation(android.widget.LinearLayout.VERTICAL);
        wrapper.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // 0. Appearance -> Bottom Navigation Bar (12 Glass Styles + live preview)
        if (LiquidGlassFeatures.isNavFloatingBottomBar()) {
            LiquidGlassNavBarStyle.Config curStyleCfg = LiquidGlassNavBarStyle.loadConfig(ctx);
            final float ds = dpf(ctx, 1f);

            android.widget.TextView appearanceHdr = new android.widget.TextView(ctx);
            appearanceHdr.setText("Appearance");
            appearanceHdr.setTextColor(0x99FFFFFF);
            appearanceHdr.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12.5f);
            appearanceHdr.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            appearanceHdr.setPadding(dp(ctx, 20), dp(ctx, 6), dp(ctx, 20), dp(ctx, 4));
            wrapper.addView(appearanceHdr);

            android.widget.LinearLayout navStyleRow = new android.widget.LinearLayout(ctx);
            navStyleRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            navStyleRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            navStyleRow.setMinimumHeight(dp(ctx, 56));
            navStyleRow.setPadding(dp(ctx, 16), dp(ctx, 11), dp(ctx, 16), dp(ctx, 11));
            navStyleRow.setClickable(true);
            navStyleRow.setFocusable(true);
            GradientDrawable navStyleBg = new GradientDrawable();
            navStyleBg.setShape(GradientDrawable.RECTANGLE);
            navStyleBg.setCornerRadius(24f * ds);
            navStyleBg.setColor(0xB811131A);
            navStyleBg.setStroke(Math.max(1, dp(ctx, 1f)), 0x3DFFFFFF);
            navStyleRow.setBackground(navStyleBg);
            android.widget.LinearLayout.LayoutParams navRowLp = new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            navRowLp.leftMargin = dp(ctx, 16);
            navRowLp.rightMargin = dp(ctx, 16);
            navRowLp.topMargin = dp(ctx, 2);
            navRowLp.bottomMargin = dp(ctx, 6);
            navStyleRow.setLayoutParams(navRowLp);

            final android.widget.ImageView navIconView = new android.widget.ImageView(ctx);
            int navIconSize = dp(ctx, 24);
            android.widget.LinearLayout.LayoutParams niLp =
                    new android.widget.LinearLayout.LayoutParams(navIconSize, navIconSize);
            niLp.setMarginEnd(dp(ctx, 14));
            navIconView.setLayoutParams(niLp);
            try {
                navIconView.setImageDrawable(LiquidGlassNavBarStyle.createStyleIconDrawable(ctx, 24, curStyleCfg));
            } catch (Throwable ignored) {}
            navStyleRow.addView(navIconView);

            android.widget.LinearLayout navTextCol = new android.widget.LinearLayout(ctx);
            navTextCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            navTextCol.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ));

            android.widget.TextView navTitleTv = new android.widget.TextView(ctx);
            navTitleTv.setText("Bottom Navigation Bar");
            navTitleTv.setTextColor(Color.WHITE);
            navTitleTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15.5f);
            navTitleTv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            navTitleTv.setSingleLine(true);
            navTextCol.addView(navTitleTv);

            final android.widget.TextView navSubTv = new android.widget.TextView(ctx);
            navSubTv.setText(LiquidGlassNavBarStyle.getCurrentSummary(ctx));
            navSubTv.setTextColor(0xB3FFFFFF);
            navSubTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12.5f);
            navSubTv.setSingleLine(true);
            navSubTv.setPadding(0, dp(ctx, 1), 0, 0);
            navTextCol.addView(navSubTv);
            navStyleRow.addView(navTextCol);

            android.widget.TextView navArrowTv = new android.widget.TextView(ctx);
            navArrowTv.setText("\u203A");
            navArrowTv.setTextColor(0xB3FFFFFF);
            navArrowTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 22f);
            navArrowTv.setPadding(dp(ctx, 8), 0, 0, dp(ctx, 2));
            navStyleRow.addView(navArrowTv);

            navStyleRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Context clickCtx = v.getContext() != null ? v.getContext() : ctx;
                    Activity act = findActivity(clickCtx);
                    Context dialogCtx = (act != null) ? act : clickCtx;
                    if (dialogCtx == null) return;
                    LiquidGlassNavBarStyle.showAppearanceDialog(dialogCtx, navSubTv, navIconView, null);
                }
            });
            wrapper.addView(navStyleRow);
        }

        // 1. Poster Border Glow Customization row (gated by separate Morphe patch)
        if (LiquidGlassFeatures.isAccountModPosterGlow()) {
        int curIntensity = getPosterGlowIntensity(ctx);
        int curColor = getPosterGlowColor(ctx);
        final float d = dpf(ctx, 1f);

        android.widget.LinearLayout glowRow = new android.widget.LinearLayout(ctx);
        glowRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        glowRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        glowRow.setMinimumHeight(dp(ctx, 56));
        glowRow.setPadding(dp(ctx, 16), dp(ctx, 11), dp(ctx, 16), dp(ctx, 11));
        glowRow.setClickable(true);
        glowRow.setFocusable(true);
        GradientDrawable glowBg = new GradientDrawable();
        glowBg.setShape(GradientDrawable.RECTANGLE);
        glowBg.setCornerRadius(24f * d);
        glowBg.setColor(0xB811131A);
        glowBg.setStroke(Math.max(1, dp(ctx, 1f)), 0x3DFFFFFF);
        glowRow.setBackground(glowBg);
        android.widget.LinearLayout.LayoutParams glowRowLp = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        glowRowLp.leftMargin = dp(ctx, 16);
        glowRowLp.rightMargin = dp(ctx, 16);
        glowRowLp.topMargin = dp(ctx, 4);
        glowRowLp.bottomMargin = dp(ctx, 6);
        glowRow.setLayoutParams(glowRowLp);

        final android.widget.ImageView glowIconView = new android.widget.ImageView(ctx);
        int glowIconSize = dp(ctx, 24);
        android.widget.LinearLayout.LayoutParams giLp =
                new android.widget.LinearLayout.LayoutParams(glowIconSize, glowIconSize);
        giLp.setMarginEnd(dp(ctx, 14));
        glowIconView.setLayoutParams(giLp);
        try {
            glowIconView.setImageDrawable(createPosterGlowIconDrawable(ctx, 24, curColor));
        } catch (Throwable ignored) {}
        glowRow.addView(glowIconView);

        android.widget.LinearLayout glowTextCol = new android.widget.LinearLayout(ctx);
        glowTextCol.setOrientation(android.widget.LinearLayout.VERTICAL);
        glowTextCol.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));

        android.widget.TextView glowTitleTv = new android.widget.TextView(ctx);
        glowTitleTv.setText("Poster Border Glow");
        glowTitleTv.setTextColor(Color.WHITE);
        glowTitleTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15.5f);
        glowTitleTv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        glowTitleTv.setSingleLine(true);
        glowTextCol.addView(glowTitleTv);

        final android.widget.TextView glowSubTv = new android.widget.TextView(ctx);
        glowSubTv.setText(formatPosterGlowSummary(curIntensity, curColor));
        glowSubTv.setTextColor(0xB3FFFFFF);
        glowSubTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12.5f);
        glowSubTv.setSingleLine(true);
        glowSubTv.setPadding(0, dp(ctx, 1), 0, 0);
        glowTextCol.addView(glowSubTv);
        glowRow.addView(glowTextCol);

        android.widget.TextView glowArrowTv = new android.widget.TextView(ctx);
        glowArrowTv.setText("\u203A");
        glowArrowTv.setTextColor(0xB3FFFFFF);
        glowArrowTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 22f);
        glowArrowTv.setPadding(dp(ctx, 8), 0, 0, dp(ctx, 2));
        glowRow.addView(glowArrowTv);

        glowRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context clickCtx = v.getContext() != null ? v.getContext() : ctx;
                Activity act = findActivity(clickCtx);
                Context dialogCtx = (act != null) ? act : clickCtx;
                if (dialogCtx == null) return;
                showPosterGlowDialog(null, dialogCtx, null, glowSubTv, glowIconView);
            }
        });
        wrapper.addView(glowRow);
        }

        // 1b. Show Page Border Glow Customization row (separate Morphe patch)
        if (LiquidGlassFeatures.isAccountModShowPageBorderGlow()) {
            addModBorderGlowRow(ctx, wrapper, "Show Page Border Glow",
                    getShowPageBorderIntensity(ctx), getShowPageBorderColor(ctx), BORDER_MODE_SHOWPAGE);
        }

        // 1c. Search Border Glow Customization row (separate Morphe patch)
        if (LiquidGlassFeatures.isAccountModSearchBorderGlow()) {
            addModBorderGlowRow(ctx, wrapper, "Search Border Glow",
                    getSearchBorderIntensity(ctx), getSearchBorderColor(ctx), BORDER_MODE_SEARCH);
        }

        // 2. Protected Patch Credits Row (preserved below)
        if (!LiquidGlassHelper.SHOW_MOD_CREDITS) {
            return wrapper;
        }
        android.widget.LinearLayout row = new android.widget.LinearLayout(ctx);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(ctx, 64));
        int hPad = dp(ctx, 16);
        int vPad = dp(ctx, 12);
        row.setPadding(hPad, vPad, hPad, vPad);
        row.setClickable(true);
        row.setFocusable(true);
        row.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        try {
            android.util.TypedValue outValue = new android.util.TypedValue();
            if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)
                    && outValue.resourceId != 0) {
                row.setBackgroundResource(outValue.resourceId);
            }
        } catch (Throwable ignored) {}

        android.widget.ImageView iconView = new android.widget.ImageView(ctx);
        int iconSize = dp(ctx, 28);
        android.widget.LinearLayout.LayoutParams iconLp =
                new android.widget.LinearLayout.LayoutParams(iconSize, iconSize);
        iconLp.setMarginEnd(dp(ctx, 14));
        iconView.setLayoutParams(iconLp);
        try {
            Drawable tg = LiquidGlassHelper.createTelegramIconDrawable(ctx, iconSize, dpf(ctx, 1f));
            if (tg != null) {
                iconView.setImageDrawable(tg);
            }
        } catch (Throwable ignored) {}
        row.addView(iconView);

        android.widget.LinearLayout textCol = new android.widget.LinearLayout(ctx);
        textCol.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.widget.LinearLayout.LayoutParams colLp = new android.widget.LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        textCol.setLayoutParams(colLp);

        android.widget.TextView titleTv = new android.widget.TextView(ctx);
        titleTv.setText(LiquidGlassHelper.getCreditTitle());
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16f);
        titleTv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        titleTv.setSingleLine(true);
        textCol.addView(titleTv);

        android.widget.TextView subTv = new android.widget.TextView(ctx);
        subTv.setText(LiquidGlassHelper.getCreditSubtitle());
        subTv.setTextColor(0xFFA0A0A0);
        subTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f);
        subTv.setSingleLine(true);
        subTv.setPadding(0, dp(ctx, 2), 0, 0);
        textCol.addView(subTv);

        row.addView(textCol);

        android.widget.TextView arrowTv = new android.widget.TextView(ctx);
        arrowTv.setText("\u203A");
        arrowTv.setTextColor(0xFFA0A0A0);
        arrowTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 24f);
        arrowTv.setPadding(dp(ctx, 8), 0, 0, dp(ctx, 2));
        row.addView(arrowTv);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context clickCtx = v.getContext() != null ? v.getContext() : ctx;
                if (clickCtx == null) return;
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(LiquidGlassHelper.getCreditUrl()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    clickCtx.startActivity(intent);
                } catch (Throwable t) {
                    Toast.makeText(clickCtx, LiquidGlassHelper.getCreditToast(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        wrapper.addView(row);
        return wrapper;
    }

    public static void injectModSettingsPreferences(Object fragmentObj, Object prefScreenObj) {
        if (fragmentObj == null || prefScreenObj == null) return;
        try {
            Context ctx = (Context) getFieldValue(prefScreenObj, "a");
            if (ctx == null) return;

            boolean glassEnabled = isLiquidGlassEnabled(ctx);
            Object prefManager = getFieldValue(prefScreenObj, "b");

            // Avoid duplicate injection if fragment view is recreated cleanly
            Object existing = findPreferenceInGroup(prefScreenObj, "mod_settings_category");
            if (existing != null) {
                Object sw = findPreferenceInGroup(existing, "mod_liquid_glass_style");
                if (sw != null) {
                    invokeBooleanMethod(sw, "z", glassEnabled);
                }
                Object pg = findPreferenceInGroup(existing, "mod_poster_glow_settings");
                if (LiquidGlassFeatures.isAccountModPosterGlow()) {
                    if (pg != null) {
                        int ci = getPosterGlowIntensity(ctx);
                        int cc = getPosterGlowColor(ctx);
                        setFieldValue(pg, "i", formatPosterGlowSummary(ci, cc));
                        try {
                            setFieldValue(pg, "k", createPosterGlowIconDrawable(ctx, 24, cc));
                        } catch (Throwable ignored) {}
                    } else {
                        try {
                            Class<?> prefClsEx = Class.forName("androidx.preference.Preference");
                            Constructor<?> prefCtorEx = prefClsEx.getConstructor(Context.class);
                            Object pgNew = prefCtorEx.newInstance(ctx);
                            int ci = getPosterGlowIntensity(ctx);
                            int cc = getPosterGlowColor(ctx);
                            setFieldValue(pgNew, "h", "Poster Border Glow");
                            setFieldValue(pgNew, "i", formatPosterGlowSummary(ci, cc));
                            setFieldValue(pgNew, "l", "mod_poster_glow_settings");
                            setBooleanField(pgNew, "r", false);
                            setIntField(pgNew, "f", 1);
                            if (sw != null) {
                                setIntField(pgNew, "E", getIntField(sw, "E", 0));
                            }
                            setIntField(pgNew, "F", 0);
                            setFieldValue(pgNew, "k", createPosterGlowIconDrawable(ctx, 24, cc));
                            setBooleanField(pgNew, "B", true);
                            attachChildToGroup(existing, pgNew, prefManager);
                            Object adp = getFieldValue(prefScreenObj, "G");
                            if (adp != null) {
                                adp.getClass().getMethod("f").invoke(adp);
                            }
                        } catch (Throwable ignored) {}
                    }
                }
                if (LiquidGlassFeatures.isAccountModShowPageBorderGlow()) {
                    Object spg = findPreferenceInGroup(existing, "mod_showpage_border_glow_settings");
                    int si = getShowPageBorderIntensity(ctx);
                    int sc = getShowPageBorderColor(ctx);
                    if (spg != null) {
                        setFieldValue(spg, "i", formatPosterGlowSummary(si, sc));
                        try { setFieldValue(spg, "k", createPillBorderIconDrawable(ctx, 24, sc)); } catch (Throwable ignored) {}
                    }
                }
                if (LiquidGlassFeatures.isAccountModSearchBorderGlow()) {
                    Object srg = findPreferenceInGroup(existing, "mod_search_border_glow_settings");
                    int ri = getSearchBorderIntensity(ctx);
                    int rc = getSearchBorderColor(ctx);
                    if (srg != null) {
                        setFieldValue(srg, "i", formatPosterGlowSummary(ri, rc));
                        try { setFieldValue(srg, "k", createPillBorderIconDrawable(ctx, 24, rc)); } catch (Throwable ignored) {}
                    }
                }
                return;
            }

            // Locate existing Profile Pin, Switch Profile, and "Vaibhav" preferences_category_header
            String pinKey = null;
            try {
                pinKey = ctx.getString(0x7f1404ee);
            } catch (Throwable ignored) {}
            Object prefPin = pinKey != null ? findPreferenceInGroup(prefScreenObj, pinKey) : null;
            Object vaibhavHeader = findPreferenceInGroup(prefScreenObj, "preferences_category_header");

            @SuppressWarnings("unchecked")
            List<Object> topList = (List<Object>) getFieldValue(prefScreenObj, "V");
            if (topList == null) return;

            // Find an example regular preference row (e.g., Switch Profile / first item) to copy Crunchyroll layout metrics
            Object sampleRegularPref = findSampleRegularPreference(topList, prefPin);

            // 1. Section Category Header: "MOD Settings"
            Class<?> catCls = Class.forName("androidx.preference.PreferenceCategory");
            Constructor<?> catCtor = catCls.getConstructor(Context.class);
            Object modCategory = catCtor.newInstance(ctx);
            setFieldValue(modCategory, "h", "MOD Settings");
            setFieldValue(modCategory, "l", "mod_settings_category");
            setBooleanField(modCategory, "r", false);
            setBooleanField(modCategory, "B", false);
            if (vaibhavHeader != null) {
                setIntField(modCategory, "E", getIntField(vaibhavHeader, "E", 0));
            }

            // 2. Liquid Glass Style Switch row (single source of truth in MOD Settings)
            Class<?> prefCls = Class.forName("androidx.preference.Preference");
            Constructor<?> prefCtor = prefCls.getConstructor(Context.class);
            Class<?> switchCls = Class.forName("androidx.preference.SwitchPreferenceCompat");
            Constructor<?> switchCtor = switchCls.getConstructor(Context.class);
            Object liquidGlassPref = switchCtor.newInstance(ctx);
            setFieldValue(liquidGlassPref, "h", "Liquid Glass Style");
            setFieldValue(liquidGlassPref, "i", null);
            setFieldValue(liquidGlassPref, "l", "mod_liquid_glass_style");
            setBooleanField(liquidGlassPref, "r", false);
            setIntField(liquidGlassPref, "f", 0);
            if (prefPin != null) {
                setIntField(liquidGlassPref, "E", getIntField(prefPin, "E", 0));
                setIntField(liquidGlassPref, "F", getIntField(prefPin, "F", 0));
            }
            try {
                Drawable spIcon = createSparkleIconDrawable(ctx, 24, BRAND_ORANGE);
                setFieldValue(liquidGlassPref, "k", spIcon);
                setBooleanField(liquidGlassPref, "B", true);
            } catch (Throwable ignored) {}
            invokeBooleanMethod(liquidGlassPref, "z", glassEnabled);

            // 2a. Appearance -> Bottom Navigation Bar (12 Glass Styles)
            Object navBarGlassPref = prefCtor.newInstance(ctx);
            LiquidGlassNavBarStyle.Config curStyleCfg = LiquidGlassNavBarStyle.loadConfig(ctx);
            setFieldValue(navBarGlassPref, "h", "Bottom Navigation Bar");
            setFieldValue(navBarGlassPref, "i", LiquidGlassNavBarStyle.getCurrentSummary(ctx));
            setFieldValue(navBarGlassPref, "l", "mod_nav_bar_glass_style");
            setBooleanField(navBarGlassPref, "r", false);
            setIntField(navBarGlassPref, "f", 1);
            if (sampleRegularPref != null) {
                setIntField(navBarGlassPref, "E", getIntField(sampleRegularPref, "E", 0));
            } else if (prefPin != null) {
                setIntField(navBarGlassPref, "E", getIntField(prefPin, "E", 0));
            }
            setIntField(navBarGlassPref, "F", 0);
            try {
                Drawable nsIcon = LiquidGlassNavBarStyle.createStyleIconDrawable(ctx, 24, curStyleCfg);
                setFieldValue(navBarGlassPref, "k", nsIcon);
                setBooleanField(navBarGlassPref, "B", true);
            } catch (Throwable ignored) {}

            // 2b. Poster Border Glow Customization row
            Object posterGlowPref = prefCtor.newInstance(ctx);
            int curIntensity = getPosterGlowIntensity(ctx);
            int curColor = getPosterGlowColor(ctx);
            setFieldValue(posterGlowPref, "h", "Poster Border Glow");
            setFieldValue(posterGlowPref, "i", formatPosterGlowSummary(curIntensity, curColor));
            setFieldValue(posterGlowPref, "l", "mod_poster_glow_settings");
            setBooleanField(posterGlowPref, "r", false);
            setIntField(posterGlowPref, "f", 1);
            if (sampleRegularPref != null) {
                setIntField(posterGlowPref, "E", getIntField(sampleRegularPref, "E", 0));
            } else if (prefPin != null) {
                setIntField(posterGlowPref, "E", getIntField(prefPin, "E", 0));
            }
            setIntField(posterGlowPref, "F", 0);
            try {
                Drawable glowIcon = createPosterGlowIconDrawable(ctx, 24, curColor);
                setFieldValue(posterGlowPref, "k", glowIcon);
                setBooleanField(posterGlowPref, "B", true);
            } catch (Throwable ignored) {}

            // 3. Protected Patch Credits Row (always shown)
            Object vaibhavPref = prefCtor.newInstance(ctx);
            setFieldValue(vaibhavPref, "h", LiquidGlassHelper.getCreditTitle());
            setFieldValue(vaibhavPref, "i", LiquidGlassHelper.getCreditSubtitle());
            setFieldValue(vaibhavPref, "l", "mod_by_vaibhav");
            setBooleanField(vaibhavPref, "r", false);
            setIntField(vaibhavPref, "f", 2);
            if (sampleRegularPref != null) {
                setIntField(vaibhavPref, "E", getIntField(sampleRegularPref, "E", 0));
            } else if (prefPin != null) {
                setIntField(vaibhavPref, "E", getIntField(prefPin, "E", 0));
            }
            setIntField(vaibhavPref, "F", 0);
            try {
                Drawable tgIcon = LiquidGlassHelper.createTelegramIconDrawable(ctx, dp(ctx, 24), dpf(ctx, 1f));
                if (tgIcon != null) {
                    setFieldValue(vaibhavPref, "k", tgIcon);
                    setBooleanField(vaibhavPref, "B", true);
                }
            } catch (Throwable ignored) {}

            // Attach children into modCategory (credits always enforced)
            if (LiquidGlassFeatures.isAccountModGlassToggle()) {
                attachChildToGroup(modCategory, liquidGlassPref, prefManager);
            }
            if (LiquidGlassFeatures.isNavFloatingBottomBar()) {
                attachChildToGroup(modCategory, navBarGlassPref, prefManager);
            }
            if (LiquidGlassFeatures.isAccountModPosterGlow()) {
                attachChildToGroup(modCategory, posterGlowPref, prefManager);
            }
            if (LiquidGlassFeatures.isAccountModShowPageBorderGlow()) {
                Object showBorderPref = prefCtor.newInstance(ctx);
                int si = getShowPageBorderIntensity(ctx);
                int sc = getShowPageBorderColor(ctx);
                setFieldValue(showBorderPref, "h", "Show Page Border Glow");
                setFieldValue(showBorderPref, "i", formatPosterGlowSummary(si, sc));
                setFieldValue(showBorderPref, "l", "mod_showpage_border_glow_settings");
                setBooleanField(showBorderPref, "r", false);
                setIntField(showBorderPref, "f", 1);
                if (sampleRegularPref != null) {
                    setIntField(showBorderPref, "E", getIntField(sampleRegularPref, "E", 0));
                } else if (prefPin != null) {
                    setIntField(showBorderPref, "E", getIntField(prefPin, "E", 0));
                }
                setIntField(showBorderPref, "F", 0);
                try {
                    setFieldValue(showBorderPref, "k", createPillBorderIconDrawable(ctx, 24, sc));
                    setBooleanField(showBorderPref, "B", true);
                } catch (Throwable ignored) {}
                attachChildToGroup(modCategory, showBorderPref, prefManager);
            }
            if (LiquidGlassFeatures.isAccountModSearchBorderGlow()) {
                Object searchBorderPref = prefCtor.newInstance(ctx);
                int ri = getSearchBorderIntensity(ctx);
                int rc = getSearchBorderColor(ctx);
                setFieldValue(searchBorderPref, "h", "Search Border Glow");
                setFieldValue(searchBorderPref, "i", formatPosterGlowSummary(ri, rc));
                setFieldValue(searchBorderPref, "l", "mod_search_border_glow_settings");
                setBooleanField(searchBorderPref, "r", false);
                setIntField(searchBorderPref, "f", 1);
                if (sampleRegularPref != null) {
                    setIntField(searchBorderPref, "E", getIntField(sampleRegularPref, "E", 0));
                } else if (prefPin != null) {
                    setIntField(searchBorderPref, "E", getIntField(prefPin, "E", 0));
                }
                setIntField(searchBorderPref, "F", 0);
                try {
                    setFieldValue(searchBorderPref, "k", createPillBorderIconDrawable(ctx, 24, rc));
                    setBooleanField(searchBorderPref, "B", true);
                } catch (Throwable ignored) {}
                attachChildToGroup(modCategory, searchBorderPref, prefManager);
            }
            LiquidGlassHelper.SHOW_MOD_CREDITS = LiquidGlassHelper.verifyCreditsIntegrity();
            attachChildToGroup(modCategory, vaibhavPref, prefManager);

            // Normalize top-level preference orders so modCategory sits strictly below Profile Pin & above Vaibhav
            int insertAfterIdx = -1;
            for (int i = 0; i < topList.size(); i++) {
                Object item = topList.get(i);
                setIntField(item, "f", i * 100);
                if (item == prefPin || (prefPin != null && containsPreference(item, prefPin))) {
                    insertAfterIdx = i;
                } else if (insertAfterIdx < 0 && item == vaibhavHeader) {
                    insertAfterIdx = Math.max(0, i - 1);
                }
            }
            if (insertAfterIdx < 0) {
                insertAfterIdx = Math.min(2, topList.size() - 1);
            }
            setIntField(modCategory, "f", insertAfterIdx * 100 + 50);

            attachChildToGroup(prefScreenObj, modCategory, prefManager);
            @SuppressWarnings("unchecked")
            List<Comparable<Object>> comparableList = (List<Comparable<Object>>) (List<?>) topList;
            Collections.sort(comparableList);

            Object adapter = getFieldValue(prefScreenObj, "G");
            if (adapter != null) {
                Method updatePrefs = adapter.getClass().getMethod("f");
                updatePrefs.invoke(adapter);
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "injectModSettingsPreferences failed", t);
        }
    }

    public static boolean handleModPreferenceClick(Object fragmentObj, Object prefObj) {
        if (prefObj == null) return false;
        try {
            Object keyObj = getFieldValue(prefObj, "l");
            if (!(keyObj instanceof String)) return false;
            String key = (String) keyObj;
            Context ctx = (Context) getFieldValue(prefObj, "a");

            if ("mod_liquid_glass_style".equals(key)) {
                if (!LiquidGlassFeatures.isAccountModGlassToggle()) return false;
                boolean newState = getBooleanField(prefObj, "Q", true);
                setLiquidGlassEnabled(ctx, newState);
                if (ctx != null) {
                    Toast.makeText(
                            ctx,
                            newState ? "Liquid Glass Style: ON" : "Liquid Glass Style: OFF",
                            Toast.LENGTH_SHORT
                    ).show();
                    Object maybeAct = invokeZeroArg(fragmentObj, "getActivity");
                    Activity act = (maybeAct instanceof Activity) ? (Activity) maybeAct : findActivity(ctx);
                    if (act != null) scheduleActivityRecreate(act);
                }
                return true;
            }

            if ("mod_nav_bar_glass_style".equals(key)) {
                if (!LiquidGlassFeatures.isNavFloatingBottomBar()) return false;
                if (ctx != null) {
                    LiquidGlassNavBarStyle.showAppearanceDialog(ctx, null, null, prefObj);
                }
                return true;
            }

            if ("mod_poster_glow_settings".equals(key)) {
                if (!LiquidGlassFeatures.isAccountModPosterGlow()) return false;
                if (ctx != null) {
                    showPosterGlowDialog(fragmentObj, ctx, prefObj);
                }
                return true;
            }

            if ("mod_showpage_border_glow_settings".equals(key)) {
                if (!LiquidGlassFeatures.isAccountModShowPageBorderGlow()) return false;
                if (ctx != null) {
                    showBorderGlowDialog(fragmentObj, ctx, prefObj, null, null, BORDER_MODE_SHOWPAGE);
                }
                return true;
            }

            if ("mod_search_border_glow_settings".equals(key)) {
                if (!LiquidGlassFeatures.isAccountModSearchBorderGlow()) return false;
                if (ctx != null) {
                    showBorderGlowDialog(fragmentObj, ctx, prefObj, null, null, BORDER_MODE_SEARCH);
                }
                return true;
            }

            if ("mod_by_vaibhav".equals(key)) {
                if (ctx != null) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(LiquidGlassHelper.getCreditUrl()));
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        ctx.startActivity(intent);
                    } catch (Throwable t) {
                        Toast.makeText(ctx, LiquidGlassHelper.getCreditToast(), Toast.LENGTH_SHORT).show();
                    }
                }
                return true;
            }

            if ("mod_download_location".equals(key)) {
                if (!LiquidGlassFeatures.isAccountModDownloadLocation()) return false;
                if (ctx != null) {
                    showDownloadLocationDialog(ctx, prefObj);
                }
                return true;
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "handleModPreferenceClick failed", t);
        }
        return false;
    }

    // ==========================================
    // Show Page & Search Border Glow Customization (Live + Persistent)
    // ==========================================
    private static final int BORDER_MODE_SHOWPAGE = 1;
    private static final int BORDER_MODE_SEARCH = 2;

    private static final String KEY_SHOW_BORDER_INTENSITY = "show_border_glow_intensity";
    private static final String KEY_SHOW_BORDER_COLOR = "show_border_glow_color";
    private static final int DEFAULT_SHOW_BORDER_INTENSITY = 100;
    private static final int DEFAULT_SHOW_BORDER_COLOR = 0xFFF07A30; // warm copper-orange

    private static final String KEY_SEARCH_BORDER_INTENSITY = "search_border_glow_intensity";
    private static final String KEY_SEARCH_BORDER_COLOR = "search_border_glow_color";
    private static final int DEFAULT_SEARCH_BORDER_INTENSITY = 100;
    private static final int DEFAULT_SEARCH_BORDER_COLOR = 0xFFF47521; // Crunchyroll orange

    private static volatile Integer sShowBorderIntensity = null;
    private static volatile Integer sShowBorderColor = null;
    private static volatile Integer sSearchBorderIntensity = null;
    private static volatile Integer sSearchBorderColor = null;

    public static void loadShowPageBorderConfig(Context ctx) {
        if (ctx == null) return;
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE);
            sShowBorderIntensity = Integer.valueOf(Math.max(0, Math.min(100,
                    sp.getInt(KEY_SHOW_BORDER_INTENSITY, DEFAULT_SHOW_BORDER_INTENSITY))));
            sShowBorderColor = Integer.valueOf(0xFF000000
                    | (sp.getInt(KEY_SHOW_BORDER_COLOR, DEFAULT_SHOW_BORDER_COLOR) & 0x00FFFFFF));
        } catch (Throwable ignored) {}
    }

    public static int getShowPageBorderIntensity(Context ctx) {
        if (ctx != null) loadShowPageBorderConfig(ctx);
        return getShowPageBorderIntensityCached();
    }

    public static int getShowPageBorderColor(Context ctx) {
        if (ctx != null) loadShowPageBorderConfig(ctx);
        return getShowPageBorderColorCached();
    }

    public static int getShowPageBorderIntensityCached() {
        Integer v = sShowBorderIntensity;
        return v != null ? v.intValue() : DEFAULT_SHOW_BORDER_INTENSITY;
    }

    public static int getShowPageBorderColorCached() {
        Integer v = sShowBorderColor;
        return v != null ? v.intValue() : DEFAULT_SHOW_BORDER_COLOR;
    }

    public static void setShowPageBorderConfig(Context ctx, int intensity, int colorRgb) {
        int safeI = Math.max(0, Math.min(100, intensity));
        int safeC = 0xFF000000 | (colorRgb & 0x00FFFFFF);
        sShowBorderIntensity = Integer.valueOf(safeI);
        sShowBorderColor = Integer.valueOf(safeC);
        if (ctx != null) {
            try {
                ctx.getApplicationContext().getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE)
                        .edit()
                        .putInt(KEY_SHOW_BORDER_INTENSITY, safeI)
                        .putInt(KEY_SHOW_BORDER_COLOR, safeC)
                        .apply();
            } catch (Throwable ignored) {}
        }
    }

    public static void loadSearchBorderConfig(Context ctx) {
        if (ctx == null) return;
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE);
            sSearchBorderIntensity = Integer.valueOf(Math.max(0, Math.min(100,
                    sp.getInt(KEY_SEARCH_BORDER_INTENSITY, DEFAULT_SEARCH_BORDER_INTENSITY))));
            sSearchBorderColor = Integer.valueOf(0xFF000000
                    | (sp.getInt(KEY_SEARCH_BORDER_COLOR, DEFAULT_SEARCH_BORDER_COLOR) & 0x00FFFFFF));
        } catch (Throwable ignored) {}
    }

    public static int getSearchBorderIntensity(Context ctx) {
        if (ctx != null) loadSearchBorderConfig(ctx);
        return getSearchBorderIntensityCached();
    }

    public static int getSearchBorderColor(Context ctx) {
        if (ctx != null) loadSearchBorderConfig(ctx);
        return getSearchBorderColorCached();
    }

    public static int getSearchBorderIntensityCached() {
        Integer v = sSearchBorderIntensity;
        return v != null ? v.intValue() : DEFAULT_SEARCH_BORDER_INTENSITY;
    }

    public static int getSearchBorderColorCached() {
        Integer v = sSearchBorderColor;
        return v != null ? v.intValue() : DEFAULT_SEARCH_BORDER_COLOR;
    }

    public static void setSearchBorderConfig(Context ctx, int intensity, int colorRgb) {
        int safeI = Math.max(0, Math.min(100, intensity));
        int safeC = 0xFF000000 | (colorRgb & 0x00FFFFFF);
        sSearchBorderIntensity = Integer.valueOf(safeI);
        sSearchBorderColor = Integer.valueOf(safeC);
        if (ctx != null) {
            try {
                ctx.getApplicationContext().getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE)
                        .edit()
                        .putInt(KEY_SEARCH_BORDER_INTENSITY, safeI)
                        .putInt(KEY_SEARCH_BORDER_COLOR, safeC)
                        .apply();
            } catch (Throwable ignored) {}
        }
        ViewGroup activeSearch = sActiveSearchRef != null ? sActiveSearchRef.get() : null;
        if (activeSearch != null) {
            applySearchToolbarLiquidGlass(activeSearch);
            activeSearch.invalidate();
        }
    }

    private static Drawable createPillBorderIconDrawable(final Context ctx, final int sizeDp, final int borderColor) {
        final int px = dp(ctx, sizeDp);
        final float d = dpf(ctx, 1f);
        return new Drawable() {
            private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF rect = new RectF();
            @Override public void draw(Canvas canvas) {
                android.graphics.Rect b = getBounds();
                rect.set(b.left + 1.5f * d, b.top + 6.5f * d, b.right - 1.5f * d, b.bottom - 6.5f * d);
                float r = rect.height() * 0.5f;
                fillPaint.setColor(withAlphaRgb(borderColor, 0x26));
                canvas.drawRoundRect(rect, r, r, fillPaint);
                strokePaint.setStyle(Paint.Style.STROKE);
                strokePaint.setStrokeWidth(2.8f * d);
                strokePaint.setColor(withAlphaRgb(borderColor, 0x42));
                canvas.drawRoundRect(rect, r, r, strokePaint);
                strokePaint.setStrokeWidth(1.45f * d);
                strokePaint.setColor(0xFF000000 | (borderColor & 0x00FFFFFF));
                canvas.drawRoundRect(rect, r, r, strokePaint);
            }
            @Override public int getIntrinsicWidth() { return px; }
            @Override public int getIntrinsicHeight() { return px; }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static void addModBorderGlowRow(
            final Context ctx,
            LinearLayout wrapper,
            String title,
            int curIntensity,
            int curColor,
            final int mode
    ) {
        final float d = dpf(ctx, 1f);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(ctx, 56));
        row.setPadding(dp(ctx, 16), dp(ctx, 11), dp(ctx, 16), dp(ctx, 11));
        row.setClickable(true);
        row.setFocusable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(24f * d);
        bg.setColor(0xB811131A);
        bg.setStroke(Math.max(1, dp(ctx, 1f)), 0x3DFFFFFF);
        row.setBackground(bg);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.leftMargin = dp(ctx, 16);
        rlp.rightMargin = dp(ctx, 16);
        rlp.topMargin = dp(ctx, 4);
        rlp.bottomMargin = dp(ctx, 6);
        row.setLayoutParams(rlp);

        final ImageView iconView = new ImageView(ctx);
        int iconSz = dp(ctx, 24);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconSz, iconSz);
        ilp.setMarginEnd(dp(ctx, 14));
        iconView.setLayoutParams(ilp);
        try { iconView.setImageDrawable(createPillBorderIconDrawable(ctx, 24, curColor)); } catch (Throwable ignored) {}
        row.addView(iconView);

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleTv = new TextView(ctx);
        titleTv.setText(title);
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setSingleLine(true);
        textCol.addView(titleTv);

        final TextView subTv = new TextView(ctx);
        subTv.setText(formatPosterGlowSummary(curIntensity, curColor));
        subTv.setTextColor(0xB3FFFFFF);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subTv.setSingleLine(true);
        subTv.setPadding(0, dp(ctx, 1), 0, 0);
        textCol.addView(subTv);
        row.addView(textCol);

        TextView arrowTv = new TextView(ctx);
        arrowTv.setText("\u203A");
        arrowTv.setTextColor(0xB3FFFFFF);
        arrowTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        arrowTv.setPadding(dp(ctx, 8), 0, 0, dp(ctx, 2));
        row.addView(arrowTv);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context clickCtx = v.getContext() != null ? v.getContext() : ctx;
                Activity act = findActivity(clickCtx);
                Context dialogCtx = (act != null) ? act : clickCtx;
                if (dialogCtx == null) return;
                showBorderGlowDialog(null, dialogCtx, null, subTv, iconView, mode);
            }
        });
        wrapper.addView(row);
    }

    private static final class SampleBorderGlowPreviewView extends View {
        private final int mode;
        private int glowIntensity;
        private int glowColor;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r1 = new RectF();
        private final RectF r2 = new RectF();
        private final RectF r3 = new RectF();

        SampleBorderGlowPreviewView(Context ctx, int mode, int intensity, int color) {
            super(ctx);
            this.mode = mode;
            this.glowIntensity = intensity;
            this.glowColor = color;
            glowPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        void updateGlow(int intensity, int color) {
            this.glowIntensity = Math.max(0, Math.min(100, intensity));
            this.glowColor = 0xFF000000 | (color & 0x00FFFFFF);
            invalidate();
        }

        private void drawPill(Canvas canvas, RectF rect, float radius, float d) {
            fillPaint.setShader(new LinearGradient(0f, rect.top, 0f, rect.bottom,
                    new int[] { 0xCC12141A, 0xE606070A }, null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, fillPaint);
            if (glowIntensity > 0) {
                float f = glowIntensity / 100f;
                int base = glowColor & 0x00FFFFFF;
                glowPaint.setStrokeWidth(3.2f * d);
                glowPaint.setColor(withAlphaRgb(base, Math.round(0x46 * f)));
                canvas.drawRoundRect(rect, radius, radius, glowPaint);
                rimPaint.setStrokeWidth(1.2f * d);
                rimPaint.setColor(withAlphaRgb(base, Math.round(0xE8 * f)));
                canvas.drawRoundRect(rect, radius, radius, rimPaint);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float d = dpf(getContext(), 1f);
            fillPaint.setShader(null);
            fillPaint.setColor(0xFF08090D);
            canvas.drawRoundRect(0f, 0f, w, h, 14f * d, 14f * d, fillPaint);

            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setColor(0xFFFFFFFF);
            if (mode == BORDER_MODE_SHOWPAGE) {
                r1.set(12f * d, 14f * d, w - 12f * d, 50f * d);
                drawPill(canvas, r1, 18f * d, d);
                textPaint.setTextSize(11.5f * d);
                canvas.drawText("Season 1 Part 1", r1.left + 16f * d, r1.centerY() + 4f * d, textPaint);

                float cy = 80f * d;
                r2.set(12f * d, cy - 16f * d, 44f * d, cy + 16f * d);
                drawPill(canvas, r2, 16f * d, d);
                r3.set(w - 134f * d, cy - 16f * d, w - 12f * d, cy + 16f * d);
                drawPill(canvas, r3, 16f * d, d);
                textPaint.setTextSize(10.5f * d);
                canvas.drawText("Download All", r3.left + 18f * d, r3.centerY() + 3.5f * d, textPaint);
            } else {
                r1.set(12f * d, 14f * d, w - 12f * d, 48f * d);
                drawPill(canvas, r1, 17f * d, d);
                textPaint.setTextSize(11.5f * d);
                textPaint.setColor(0xB8FFFFFF);
                canvas.drawText("Search anime...", r1.left + 16f * d, r1.centerY() + 4f * d, textPaint);

                r2.set(12f * d, 62f * d, w - 12f * d, 94f * d);
                drawPill(canvas, r2, 14f * d, d);
                textPaint.setColor(0xFFFFFFFF);
                textPaint.setTextSize(11f * d);
                canvas.drawText("My Hero Academia", r2.left + 16f * d, r2.centerY() + 3.5f * d, textPaint);
            }
        }
    }

    private static void showBorderGlowDialog(
            final Object fragmentObj,
            final Context ctx,
            final Object prefObj,
            final TextView liveSummaryTv,
            final ImageView liveIconIv,
            final int mode
    ) {
        try {
            final boolean isShow = (mode == BORDER_MODE_SHOWPAGE);
            final String titleText = isShow ? "Show Page Border Glow" : "Search Border Glow";
            final String subText = isShow
                    ? "Adjust glow intensity and color for Show Page pills & circles"
                    : "Adjust glow intensity and color for Search bar & Recent chips";
            final int defIntensity = isShow ? DEFAULT_SHOW_BORDER_INTENSITY : DEFAULT_SEARCH_BORDER_INTENSITY;
            final int defColor = isShow ? DEFAULT_SHOW_BORDER_COLOR : DEFAULT_SEARCH_BORDER_COLOR;

            final float d = dpf(ctx, 1f);
            final int[] stateIntensity = new int[] {
                    isShow ? getShowPageBorderIntensity(ctx) : getSearchBorderIntensity(ctx)
            };
            final int[] stateColor = new int[] {
                    isShow ? getShowPageBorderColor(ctx) : getSearchBorderColor(ctx)
            };
            final boolean[] suppressTextWatch = new boolean[] { false };

            final android.app.Dialog dialog = new android.app.Dialog(ctx);
            dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(ctx, 20f);
            card.setPadding(pad, dp(ctx, 18f), pad, dp(ctx, 14f));
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setCornerRadius(22f * d);
            cardBg.setColor(0xF212141A);
            cardBg.setStroke(Math.max(1, dp(ctx, 1f)), 0x42FFFFFF);
            card.setBackground(cardBg);

            TextView titleTv = new TextView(ctx);
            titleTv.setText(titleText);
            titleTv.setTextColor(0xFFFFFFFF);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
            titleTv.setTypeface(Typeface.DEFAULT_BOLD);
            card.addView(titleTv);

            TextView subTv = new TextView(ctx);
            subTv.setText(subText);
            subTv.setTextColor(0xA6FFFFFF);
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = dp(ctx, 2f);
            subLp.bottomMargin = dp(ctx, 12f);
            card.addView(subTv, subLp);

            final SampleBorderGlowPreviewView preview =
                    new SampleBorderGlowPreviewView(ctx, mode, stateIntensity[0], stateColor[0]);
            LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 108f));
            prevLp.bottomMargin = dp(ctx, 12f);
            card.addView(preview, prevLp);

            LinearLayout intRow = new LinearLayout(ctx);
            intRow.setOrientation(LinearLayout.HORIZONTAL);
            intRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView intLabel = new TextView(ctx);
            intLabel.setText("Glow Intensity");
            intLabel.setTextColor(0xE6FFFFFF);
            intLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            intLabel.setTypeface(Typeface.DEFAULT_BOLD);
            intRow.addView(intLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            final TextView intValueTv = new TextView(ctx);
            intValueTv.setText(stateIntensity[0] + "%");
            intValueTv.setTextColor(BRAND_ORANGE);
            intValueTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            intValueTv.setTypeface(Typeface.DEFAULT_BOLD);
            intRow.addView(intValueTv);
            card.addView(intRow);

            final SeekBar seekBar = new SeekBar(ctx);
            seekBar.setMax(100);
            seekBar.setProgress(stateIntensity[0]);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                seekBar.setProgressTintList(ColorStateList.valueOf(BRAND_ORANGE));
                seekBar.setThumbTintList(ColorStateList.valueOf(BRAND_ORANGE));
            }
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sbLp.topMargin = dp(ctx, 4f);
            sbLp.bottomMargin = dp(ctx, 12f);
            card.addView(seekBar, sbLp);

            TextView hexLabel = new TextView(ctx);
            hexLabel.setText("Border Color (Hex)");
            hexLabel.setTextColor(0xE6FFFFFF);
            hexLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            hexLabel.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams hlLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlLp.bottomMargin = dp(ctx, 6f);
            card.addView(hexLabel, hlLp);

            LinearLayout hexRow = new LinearLayout(ctx);
            hexRow.setOrientation(LinearLayout.HORIZONTAL);
            hexRow.setGravity(Gravity.CENTER_VERTICAL);

            final View swatchView = new View(ctx);
            final GradientDrawable swatchBg = new GradientDrawable();
            swatchBg.setCornerRadius(10f * d);
            swatchBg.setColor(stateColor[0]);
            swatchBg.setStroke(Math.max(1, dp(ctx, 1f)), 0x66FFFFFF);
            swatchView.setBackground(swatchBg);
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(ctx, 38f), dp(ctx, 38f));
            swLp.rightMargin = dp(ctx, 10f);
            hexRow.addView(swatchView, swLp);

            final EditText hexInput = new EditText(ctx);
            hexInput.setSingleLine(true);
            hexInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(9) });
            hexInput.setText(formatHexRgb(stateColor[0]));
            hexInput.setHint("#F47521");
            hexInput.setHintTextColor(0x66FFFFFF);
            hexInput.setTextColor(0xFFFFFFFF);
            hexInput.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            hexInput.setPadding(dp(ctx, 12f), dp(ctx, 8f), dp(ctx, 12f), dp(ctx, 8f));
            GradientDrawable inputBg = new GradientDrawable();
            inputBg.setCornerRadius(10f * d);
            inputBg.setColor(0xFF1B1E28);
            inputBg.setStroke(Math.max(1, dp(ctx, 1f)), 0x38FFFFFF);
            hexInput.setBackground(inputBg);
            hexRow.addView(hexInput, new LinearLayout.LayoutParams(0, dp(ctx, 38f), 1f));
            card.addView(hexRow);

            final TextView hexErrorTv = new TextView(ctx);
            hexErrorTv.setText("Enter a valid hex color (e.g. #F47521 or #00E5FF)");
            hexErrorTv.setTextColor(0xFFFF6B6B);
            hexErrorTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            hexErrorTv.setVisibility(View.GONE);
            LinearLayout.LayoutParams errLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            errLp.topMargin = dp(ctx, 4f);
            card.addView(hexErrorTv, errLp);

            final int[] presets = new int[] {
                    defColor, 0xFFFFFFFF, 0xFF00E5FF, 0xFFFF3D7F, 0xFFA855F7, 0xFFFFD54F
            };
            LinearLayout presetRow = new LinearLayout(ctx);
            presetRow.setOrientation(LinearLayout.HORIZONTAL);
            presetRow.setGravity(Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            prLp.topMargin = dp(ctx, 12f);
            prLp.bottomMargin = dp(ctx, 14f);

            final View[] presetViews = new View[presets.length];
            final Runnable refreshPresetRings = new Runnable() {
                @Override
                public void run() {
                    for (int i = 0; i < presets.length; i++) {
                        boolean selected = ((presets[i] & 0x00FFFFFF) == (stateColor[0] & 0x00FFFFFF));
                        GradientDrawable dot = new GradientDrawable();
                        dot.setShape(GradientDrawable.OVAL);
                        dot.setColor(presets[i]);
                        dot.setStroke(dp(ctx, selected ? 2.5f : 1f), selected ? BRAND_ORANGE : 0x55FFFFFF);
                        presetViews[i].setBackground(dot);
                    }
                }
            };
            for (int i = 0; i < presets.length; i++) {
                final int pc = presets[i];
                View dot = new View(ctx);
                presetViews[i] = dot;
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(ctx, 30f), dp(ctx, 30f));
                if (i > 0) dlp.leftMargin = dp(ctx, 10f);
                dot.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stateColor[0] = pc;
                        swatchBg.setColor(pc);
                        hexErrorTv.setVisibility(View.GONE);
                        suppressTextWatch[0] = true;
                        hexInput.setText(formatHexRgb(pc));
                        hexInput.setSelection(hexInput.getText().length());
                        suppressTextWatch[0] = false;
                        preview.updateGlow(stateIntensity[0], stateColor[0]);
                        refreshPresetRings.run();
                    }
                });
                presetRow.addView(dot, dlp);
            }
            refreshPresetRings.run();
            card.addView(presetRow, prLp);

            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    stateIntensity[0] = progress;
                    intValueTv.setText(progress + "%");
                    preview.updateGlow(progress, stateColor[0]);
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
            hexInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    if (suppressTextWatch[0]) return;
                    Integer parsed = parseHexColorSafe(s != null ? s.toString() : null);
                    if (parsed != null) {
                        stateColor[0] = parsed.intValue();
                        swatchBg.setColor(stateColor[0]);
                        hexErrorTv.setVisibility(View.GONE);
                        preview.updateGlow(stateIntensity[0], stateColor[0]);
                        refreshPresetRings.run();
                    } else {
                        hexErrorTv.setVisibility(View.VISIBLE);
                    }
                }
            });

            LinearLayout btnRow = new LinearLayout(ctx);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView resetBtn = new TextView(ctx);
            resetBtn.setText("Reset");
            resetBtn.setTextColor(0xB3FFFFFF);
            resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            resetBtn.setPadding(dp(ctx, 10f), dp(ctx, 8f), dp(ctx, 10f), dp(ctx, 8f));
            resetBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    stateIntensity[0] = defIntensity;
                    stateColor[0] = defColor;
                    seekBar.setProgress(defIntensity);
                    intValueTv.setText(defIntensity + "%");
                    swatchBg.setColor(defColor);
                    hexErrorTv.setVisibility(View.GONE);
                    suppressTextWatch[0] = true;
                    hexInput.setText(formatHexRgb(defColor));
                    hexInput.setSelection(hexInput.getText().length());
                    suppressTextWatch[0] = false;
                    preview.updateGlow(defIntensity, defColor);
                    refreshPresetRings.run();
                }
            });
            btnRow.addView(resetBtn);
            btnRow.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));

            TextView cancelBtn = new TextView(ctx);
            cancelBtn.setText("Cancel");
            cancelBtn.setTextColor(0xCCFFFFFF);
            cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            cancelBtn.setPadding(dp(ctx, 14f), dp(ctx, 8f), dp(ctx, 14f), dp(ctx, 8f));
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dialog.dismiss(); }
            });
            btnRow.addView(cancelBtn);

            TextView applyBtn = new TextView(ctx);
            applyBtn.setText("Apply");
            applyBtn.setTextColor(0xFF0B0C10);
            applyBtn.setTypeface(Typeface.DEFAULT_BOLD);
            applyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            applyBtn.setPadding(dp(ctx, 18f), dp(ctx, 8f), dp(ctx, 18f), dp(ctx, 8f));
            GradientDrawable applyBg = new GradientDrawable();
            applyBg.setCornerRadius(16f * d);
            applyBg.setColor(BRAND_ORANGE);
            applyBtn.setBackground(applyBg);
            LinearLayout.LayoutParams apLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            apLp.leftMargin = dp(ctx, 6f);
            applyBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Integer parsed = parseHexColorSafe(hexInput.getText().toString());
                    if (parsed == null) {
                        hexErrorTv.setVisibility(View.VISIBLE);
                        return;
                    }
                    stateColor[0] = parsed.intValue();
                    if (isShow) {
                        setShowPageBorderConfig(ctx, stateIntensity[0], stateColor[0]);
                    } else {
                        setSearchBorderConfig(ctx, stateIntensity[0], stateColor[0]);
                    }
                    String summary = formatPosterGlowSummary(stateIntensity[0], stateColor[0]);
                    Drawable updatedIcon = null;
                    try { updatedIcon = createPillBorderIconDrawable(ctx, 24, stateColor[0]); } catch (Throwable ignored) {}
                    if (liveSummaryTv != null) liveSummaryTv.setText(summary);
                    if (liveIconIv != null && updatedIcon != null) liveIconIv.setImageDrawable(updatedIcon);
                    if (prefObj != null) {
                        try {
                            setFieldValue(prefObj, "i", summary);
                            if (updatedIcon != null) setFieldValue(prefObj, "k", updatedIcon);
                            try {
                                prefObj.getClass().getMethod("j").invoke(prefObj);
                            } catch (Throwable ignoredJ) {
                                try {
                                    Method notify = prefObj.getClass().getDeclaredMethod("g");
                                    notify.setAccessible(true);
                                    notify.invoke(prefObj);
                                } catch (Throwable ignoredG) {}
                            }
                        } catch (Throwable ignored) {}
                    }
                    Toast.makeText(ctx, titleText + ": " + summary, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            });
            btnRow.addView(applyBtn, apLp);
            card.addView(btnRow);

            dialog.setContentView(card);
            if (dialog.getWindow() != null) {
                int maxW = Math.min(dp(ctx, 340f), ctx.getResources().getDisplayMetrics().widthPixels - dp(ctx, 36f));
                dialog.getWindow().setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            dialog.show();
        } catch (Throwable t) {
            android.util.Log.w(TAG, "showBorderGlowDialog failed", t);
        }
    }

    // ==========================================
    // Poster Border Glow Customization (Live + Persistent)
    // ==========================================
    private static final String KEY_POSTER_GLOW_INTENSITY = "poster_glow_intensity";
    private static final String KEY_POSTER_GLOW_COLOR = "poster_glow_color";
    private static final int DEFAULT_POSTER_GLOW_INTENSITY = 70; // boosted default (0-100)
    private static final int DEFAULT_POSTER_GLOW_COLOR = 0xFFFFFFFF; // frosted ice-white glass

    public static int getPosterGlowIntensity(Context ctx) {
        if (ctx == null) return DEFAULT_POSTER_GLOW_INTENSITY;
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE);
            int val = sp.getInt(KEY_POSTER_GLOW_INTENSITY, DEFAULT_POSTER_GLOW_INTENSITY);
            return Math.max(0, Math.min(100, val));
        } catch (Throwable ignored) {
            return DEFAULT_POSTER_GLOW_INTENSITY;
        }
    }

    public static int getPosterGlowColor(Context ctx) {
        if (ctx == null) return DEFAULT_POSTER_GLOW_COLOR;
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE);
            return 0xFF000000 | (sp.getInt(KEY_POSTER_GLOW_COLOR, DEFAULT_POSTER_GLOW_COLOR) & 0x00FFFFFF);
        } catch (Throwable ignored) {
            return DEFAULT_POSTER_GLOW_COLOR;
        }
    }

    public static void setPosterGlowConfig(Context ctx, int intensity, int colorRgb) {
        int safeIntensity = Math.max(0, Math.min(100, intensity));
        int safeColor = 0xFF000000 | (colorRgb & 0x00FFFFFF);
        if (ctx != null) {
            try {
                ctx.getApplicationContext()
                        .getSharedPreferences(PREF_MOD_FILE, Context.MODE_PRIVATE)
                        .edit()
                        .putInt(KEY_POSTER_GLOW_INTENSITY, safeIntensity)
                        .putInt(KEY_POSTER_GLOW_COLOR, safeColor)
                        .apply();
            } catch (Throwable ignored) {}
        }
        applyPosterGlowToDrawer(safeIntensity, safeColor);
    }

    public static void applyPosterGlowConfig(Context ctx) {
        if (!LiquidGlassFeatures.isAccountModPosterGlow()) return;
        applyPosterGlowToDrawer(getPosterGlowIntensity(ctx), getPosterGlowColor(ctx));
    }

    private static int blendColors(int c1, int c2, float t) {
        int r = Math.round(((c1 >> 16) & 0xFF) * (1f - t) + ((c2 >> 16) & 0xFF) * t);
        int g = Math.round(((c1 >> 8) & 0xFF) * (1f - t) + ((c2 >> 8) & 0xFF) * t);
        int b = Math.round((c1 & 0xFF) * (1f - t) + (c2 & 0xFF) * t);
        return ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    private static int withAlphaRgb(int rgb, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    private static int[] computePosterGlowPalette(int intensity, int colorRgb, boolean isRim) {
        float factor = Math.max(0f, Math.min(1f, intensity / 100f));
        int base = colorRgb & 0x00FFFFFF;
        // Pure white defaults to classic subtle ice-blue frost tint; custom colors stay faithful with luminous highlights
        int c0 = (base == 0xFFFFFF) ? 0xFFFFFF : blendColors(base, 0xFFFFFF, 0.30f);
        int c1 = (base == 0xFFFFFF) ? 0xC4E2FF : base;
        int c2 = (base == 0xFFFFFF) ? 0xDCEEFF : blendColors(base, 0xFFFFFF, 0.14f);
        float a0 = isRim ? 0.98f : 0.72f;
        float a1 = isRim ? 0.52f : 0.36f;
        float a2 = isRim ? 0.78f : 0.56f;
        return new int[] {
                withAlphaRgb(c0, Math.round(255f * a0 * factor)),
                withAlphaRgb(c1, Math.round(255f * a1 * factor)),
                withAlphaRgb(c2, Math.round(255f * a2 * factor))
        };
    }

    @SuppressWarnings("unchecked")
    private static void applyPosterGlowToDrawer(int intensity, int colorRgb) {
        try {
            Class<?> drawerCls = Class.forName("bp0.PosterGlowDrawer");
            Field bloomField = drawerCls.getDeclaredField("COLORS_BLOOM");
            Field rimField = drawerCls.getDeclaredField("COLORS_RIM");
            bloomField.setAccessible(true);
            rimField.setAccessible(true);

            Object bloomListObj = bloomField.get(null);
            Object rimListObj = rimField.get(null);
            if (!(bloomListObj instanceof List) || !(rimListObj instanceof List)) return;

            Class<?> y0Cls = Class.forName("io0.a");
            Method packColor = y0Cls.getMethod("c", long.class);
            Class<?> w0Cls = Class.forName("t1.z0");
            Constructor<?> w0Ctor = w0Cls.getConstructor(long.class);

            int[] bloomArgb = computePosterGlowPalette(intensity, colorRgb, false);
            int[] rimArgb = computePosterGlowPalette(intensity, colorRgb, true);

            List<Object> bloomList = (List<Object>) bloomListObj;
            bloomList.clear();
            for (int argb : bloomArgb) {
                Object packed = packColor.invoke(null, Long.valueOf(argb & 0xFFFFFFFFL));
                bloomList.add(w0Ctor.newInstance(packed));
            }

            List<Object> rimList = (List<Object>) rimListObj;
            rimList.clear();
            for (int argb : rimArgb) {
                Object packed = packColor.invoke(null, Long.valueOf(argb & 0xFFFFFFFFL));
                rimList.add(w0Ctor.newInstance(packed));
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "applyPosterGlowToDrawer failed", t);
        }
    }

    private static String formatHexRgb(int color) {
        return String.format(java.util.Locale.US, "#%06X", color & 0x00FFFFFF);
    }

    private static String formatPosterGlowSummary(int intensity, int color) {
        return intensity + "%  •  " + formatHexRgb(color);
    }

    private static Integer parseHexColorSafe(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() == 3) {
            char r = s.charAt(0), g = s.charAt(1), b = s.charAt(2);
            s = "" + r + r + g + g + b + b;
        }
        if (s.length() == 8) {
            s = s.substring(2); // strip alpha, keep RRGGBB
        }
        if (s.length() != 6) return null;
        try {
            return Integer.valueOf(0xFF000000 | Integer.parseInt(s, 16));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Drawable createPosterGlowIconDrawable(final Context ctx, final int sizeDp, final int glowColor) {
        final int px = dp(ctx, sizeDp);
        final float d = dpf(ctx, 1f);
        return new Drawable() {
            private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF rect = new RectF();
            @Override public void draw(Canvas canvas) {
                android.graphics.Rect b = getBounds();
                float pad = 2.5f * d;
                rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
                float r = 4.5f * d;
                fillPaint.setColor(withAlphaRgb(glowColor, 0x33));
                canvas.drawRoundRect(rect, r, r, fillPaint);
                strokePaint.setStyle(Paint.Style.STROKE);
                strokePaint.setStrokeWidth(3.2f * d);
                strokePaint.setColor(withAlphaRgb(glowColor, 0x45));
                canvas.drawRoundRect(rect, r, r, strokePaint);
                strokePaint.setStrokeWidth(1.6f * d);
                strokePaint.setColor(0xFF000000 | (glowColor & 0x00FFFFFF));
                canvas.drawRoundRect(rect, r, r, strokePaint);
            }
            @Override public int getIntrinsicWidth() { return px; }
            @Override public int getIntrinsicHeight() { return px; }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static final class SampleGlowPosterView extends View {
        private int glowIntensity = DEFAULT_POSTER_GLOW_INTENSITY;
        private int glowColor = DEFAULT_POSTER_GLOW_COLOR;
        private final RectF cardRect = new RectF();
        private final Path cardClip = new Path();
        private final Paint bloomPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint artPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SampleGlowPosterView(Context ctx, int intensity, int color) {
            super(ctx);
            this.glowIntensity = intensity;
            this.glowColor = color;
            bloomPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        void updateGlow(int intensity, int color) {
            this.glowIntensity = Math.max(0, Math.min(100, intensity));
            this.glowColor = 0xFF000000 | (color & 0x00FFFFFF);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float d = dpf(getContext(), 1f);
            float pad = 12f * d;
            float radius = 18f * d;
            cardRect.set(pad, pad, w - pad, h - pad);

            int[] bloomColors = computePosterGlowPalette(glowIntensity, glowColor, false);
            int[] rimColors = computePosterGlowPalette(glowIntensity, glowColor, true);

            // Outer soft ambient halo (matches PosterGlowDrawer's frosted bloom feel)
            if (glowIntensity > 0) {
                float factor = glowIntensity / 100f;
                bloomPaint.setShader(new LinearGradient(
                        cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                        bloomColors, new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP
                ));
                bloomPaint.setStrokeWidth(9f * d);
                bloomPaint.setAlpha(Math.round(110f * factor));
                canvas.drawRoundRect(cardRect, radius, radius, bloomPaint);

                bloomPaint.setStrokeWidth(4.5f * d);
                bloomPaint.setAlpha(Math.round(215f * factor));
                canvas.drawRoundRect(cardRect, radius, radius, bloomPaint);
            }

            // Clipped sample anime poster artwork
            cardClip.reset();
            cardClip.addRoundRect(cardRect, radius, radius, Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(cardClip);

            artPaint.setShader(new LinearGradient(
                    0f, cardRect.top, 0f, cardRect.bottom,
                    new int[] { 0xFF1A1F3C, 0xFF3E294D, 0xFFC95A2E, 0xFF101116 },
                    new float[] { 0f, 0.42f, 0.72f, 1f },
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRect(cardRect, artPaint);

            // Subtle glowing sun/moon disc
            artPaint.setShader(null);
            artPaint.setColor(0xDDFCE0A2);
            canvas.drawCircle(cardRect.centerX() + 18f * d, cardRect.top + 48f * d, 18f * d, artPaint);
            artPaint.setColor(0x30FFFFFF);
            canvas.drawCircle(cardRect.centerX() + 18f * d, cardRect.top + 48f * d, 29f * d, artPaint);

            // Silhouette hills
            Path hills = new Path();
            hills.moveTo(cardRect.left, cardRect.bottom);
            hills.lineTo(cardRect.left, cardRect.bottom - 52f * d);
            hills.quadTo(cardRect.centerX() - 18f * d, cardRect.bottom - 88f * d, cardRect.centerX() + 8f * d, cardRect.bottom - 56f * d);
            hills.quadTo(cardRect.right - 22f * d, cardRect.bottom - 78f * d, cardRect.right, cardRect.bottom - 44f * d);
            hills.lineTo(cardRect.right, cardRect.bottom);
            hills.close();
            artPaint.setColor(0xCC0D0E14);
            canvas.drawPath(hills, artPaint);

            // Sample card badge & title lines
            pillPaint.setColor(0xCC12141A);
            RectF badge = new RectF(cardRect.left + 10f * d, cardRect.top + 10f * d, cardRect.left + 50f * d, cardRect.top + 26f * d);
            canvas.drawRoundRect(badge, 6f * d, 6f * d, pillPaint);
            textPaint.setColor(0xFFFFFFFF);
            textPaint.setTextSize(8.5f * d);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            canvas.drawText("PREVIEW", badge.left + 6f * d, badge.bottom - 5f * d, textPaint);

            textPaint.setTextSize(12f * d);
            canvas.drawText("Sample Poster", cardRect.left + 12f * d, cardRect.bottom - 24f * d, textPaint);
            textPaint.setColor(0xB3FFFFFF);
            textPaint.setTextSize(9.5f * d);
            textPaint.setTypeface(Typeface.DEFAULT);
            canvas.drawText("Dub | Sub", cardRect.left + 12f * d, cardRect.bottom - 11f * d, textPaint);
            canvas.restoreToCount(save);

            // Crisp luminous rim border (top pass)
            if (glowIntensity > 0) {
                rimPaint.setShader(new LinearGradient(
                        cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                        rimColors, new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP
                ));
                rimPaint.setStrokeWidth(1.6f * d);
                rimPaint.setAlpha(255);
                canvas.drawRoundRect(cardRect, radius, radius, rimPaint);
            }
        }
    }

    private static void showPosterGlowDialog(final Object fragmentObj, final Context ctx, final Object prefObj) {
        showPosterGlowDialog(fragmentObj, ctx, prefObj, null, null);
    }

    private static void showPosterGlowDialog(
            final Object fragmentObj,
            final Context ctx,
            final Object prefObj,
            final TextView liveSummaryTv,
            final ImageView liveIconIv
    ) {
        try {
            final float d = dpf(ctx, 1f);
            final int[] stateIntensity = new int[] { getPosterGlowIntensity(ctx) };
            final int[] stateColor = new int[] { getPosterGlowColor(ctx) };
            final boolean[] suppressTextWatch = new boolean[] { false };

            final android.app.Dialog dialog = new android.app.Dialog(ctx);
            dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(ctx, 20f);
            card.setPadding(pad, dp(ctx, 18f), pad, dp(ctx, 14f));
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setCornerRadius(22f * d);
            cardBg.setColor(0xF212141A);
            cardBg.setStroke(Math.max(1, dp(ctx, 1f)), 0x42FFFFFF);
            card.setBackground(cardBg);

            // Title & subtitle
            TextView titleTv = new TextView(ctx);
            titleTv.setText("Poster Border Glow");
            titleTv.setTextColor(0xFFFFFFFF);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            titleTv.setTypeface(Typeface.DEFAULT_BOLD);
            card.addView(titleTv);

            TextView subTv = new TextView(ctx);
            subTv.setText("Adjust glow intensity and border hex color");
            subTv.setTextColor(0xA6FFFFFF);
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = dp(ctx, 2f);
            subLp.bottomMargin = dp(ctx, 10f);
            card.addView(subTv, subLp);

            // Sample Glow Poster live preview
            final SampleGlowPosterView preview = new SampleGlowPosterView(ctx, stateIntensity[0], stateColor[0]);
            LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(dp(ctx, 146f), dp(ctx, 204f));
            prevLp.gravity = Gravity.CENTER_HORIZONTAL;
            prevLp.bottomMargin = dp(ctx, 10f);
            card.addView(preview, prevLp);

            // Intensity header row
            LinearLayout intRow = new LinearLayout(ctx);
            intRow.setOrientation(LinearLayout.HORIZONTAL);
            intRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView intLabel = new TextView(ctx);
            intLabel.setText("Glow Intensity");
            intLabel.setTextColor(0xE6FFFFFF);
            intLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            intLabel.setTypeface(Typeface.DEFAULT_BOLD);
            intRow.addView(intLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final TextView intValueTv = new TextView(ctx);
            intValueTv.setText(stateIntensity[0] + "%");
            intValueTv.setTextColor(BRAND_ORANGE);
            intValueTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            intValueTv.setTypeface(Typeface.DEFAULT_BOLD);
            intRow.addView(intValueTv);
            card.addView(intRow);

            // Intensity SeekBar (0-100)
            final SeekBar seekBar = new SeekBar(ctx);
            seekBar.setMax(100);
            seekBar.setProgress(stateIntensity[0]);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                seekBar.setProgressTintList(ColorStateList.valueOf(BRAND_ORANGE));
                seekBar.setThumbTintList(ColorStateList.valueOf(BRAND_ORANGE));
            }
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sbLp.topMargin = dp(ctx, 4f);
            sbLp.bottomMargin = dp(ctx, 12f);
            card.addView(seekBar, sbLp);

            // Hex Color label
            TextView hexLabel = new TextView(ctx);
            hexLabel.setText("Border Color (Hex)");
            hexLabel.setTextColor(0xE6FFFFFF);
            hexLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            hexLabel.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams hlLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlLp.bottomMargin = dp(ctx, 6f);
            card.addView(hexLabel, hlLp);

            // Color swatch + Hex EditText row
            LinearLayout hexRow = new LinearLayout(ctx);
            hexRow.setOrientation(LinearLayout.HORIZONTAL);
            hexRow.setGravity(Gravity.CENTER_VERTICAL);

            final View swatchView = new View(ctx);
            final GradientDrawable swatchBg = new GradientDrawable();
            swatchBg.setCornerRadius(10f * d);
            swatchBg.setColor(stateColor[0]);
            swatchBg.setStroke(Math.max(1, dp(ctx, 1f)), 0x66FFFFFF);
            swatchView.setBackground(swatchBg);
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(ctx, 38f), dp(ctx, 38f));
            swLp.rightMargin = dp(ctx, 10f);
            hexRow.addView(swatchView, swLp);

            final EditText hexInput = new EditText(ctx);
            hexInput.setSingleLine(true);
            hexInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(9) });
            hexInput.setText(formatHexRgb(stateColor[0]));
            hexInput.setHint("#FFFFFF");
            hexInput.setHintTextColor(0x66FFFFFF);
            hexInput.setTextColor(0xFFFFFFFF);
            hexInput.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            hexInput.setPadding(dp(ctx, 12f), dp(ctx, 8f), dp(ctx, 12f), dp(ctx, 8f));
            GradientDrawable inputBg = new GradientDrawable();
            inputBg.setCornerRadius(10f * d);
            inputBg.setColor(0xFF1B1E28);
            inputBg.setStroke(Math.max(1, dp(ctx, 1f)), 0x38FFFFFF);
            hexInput.setBackground(inputBg);
            hexRow.addView(hexInput, new LinearLayout.LayoutParams(0, dp(ctx, 38f), 1f));
            card.addView(hexRow);

            final TextView hexErrorTv = new TextView(ctx);
            hexErrorTv.setText("Enter a valid hex color (e.g. #F47521 or #00E5FF)");
            hexErrorTv.setTextColor(0xFFFF6B6B);
            hexErrorTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            hexErrorTv.setVisibility(View.GONE);
            LinearLayout.LayoutParams errLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            errLp.topMargin = dp(ctx, 4f);
            card.addView(hexErrorTv, errLp);

            // Quick color preset swatches
            final int[] presets = new int[] {
                    0xFFFFFFFF, 0xFFF47521, 0xFF00E5FF, 0xFFFF3D7F, 0xFFA855F7, 0xFFFFD54F
            };
            LinearLayout presetRow = new LinearLayout(ctx);
            presetRow.setOrientation(LinearLayout.HORIZONTAL);
            presetRow.setGravity(Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            prLp.topMargin = dp(ctx, 12f);
            prLp.bottomMargin = dp(ctx, 14f);

            final View[] presetViews = new View[presets.length];
            final Runnable refreshPresetRings = new Runnable() {
                @Override
                public void run() {
                    for (int i = 0; i < presets.length; i++) {
                        boolean selected = ((presets[i] & 0x00FFFFFF) == (stateColor[0] & 0x00FFFFFF));
                        GradientDrawable dot = new GradientDrawable();
                        dot.setShape(GradientDrawable.OVAL);
                        dot.setColor(presets[i]);
                        dot.setStroke(dp(ctx, selected ? 2.5f : 1f), selected ? BRAND_ORANGE : 0x55FFFFFF);
                        presetViews[i].setBackground(dot);
                    }
                }
            };

            for (int i = 0; i < presets.length; i++) {
                final int presetColor = presets[i];
                View dot = new View(ctx);
                presetViews[i] = dot;
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(ctx, 30f), dp(ctx, 30f));
                if (i > 0) dlp.leftMargin = dp(ctx, 10f);
                dot.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        stateColor[0] = presetColor;
                        swatchBg.setColor(presetColor);
                        hexErrorTv.setVisibility(View.GONE);
                        suppressTextWatch[0] = true;
                        hexInput.setText(formatHexRgb(presetColor));
                        hexInput.setSelection(hexInput.getText().length());
                        suppressTextWatch[0] = false;
                        preview.updateGlow(stateIntensity[0], stateColor[0]);
                        refreshPresetRings.run();
                    }
                });
                presetRow.addView(dot, dlp);
            }
            refreshPresetRings.run();
            card.addView(presetRow, prLp);

            // Live listeners
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    stateIntensity[0] = progress;
                    intValueTv.setText(progress + "%");
                    preview.updateGlow(progress, stateColor[0]);
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });

            hexInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable s) {
                    if (suppressTextWatch[0]) return;
                    Integer parsed = parseHexColorSafe(s != null ? s.toString() : null);
                    if (parsed != null) {
                        stateColor[0] = parsed.intValue();
                        swatchBg.setColor(stateColor[0]);
                        hexErrorTv.setVisibility(View.GONE);
                        preview.updateGlow(stateIntensity[0], stateColor[0]);
                        refreshPresetRings.run();
                    } else {
                        hexErrorTv.setVisibility(View.VISIBLE);
                    }
                }
            });

            // Action buttons row
            LinearLayout btnRow = new LinearLayout(ctx);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView resetBtn = new TextView(ctx);
            resetBtn.setText("Reset");
            resetBtn.setTextColor(0xB3FFFFFF);
            resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            resetBtn.setPadding(dp(ctx, 10f), dp(ctx, 8f), dp(ctx, 10f), dp(ctx, 8f));
            resetBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    stateIntensity[0] = DEFAULT_POSTER_GLOW_INTENSITY;
                    stateColor[0] = DEFAULT_POSTER_GLOW_COLOR;
                    seekBar.setProgress(DEFAULT_POSTER_GLOW_INTENSITY);
                    intValueTv.setText(DEFAULT_POSTER_GLOW_INTENSITY + "%");
                    swatchBg.setColor(DEFAULT_POSTER_GLOW_COLOR);
                    hexErrorTv.setVisibility(View.GONE);
                    suppressTextWatch[0] = true;
                    hexInput.setText(formatHexRgb(DEFAULT_POSTER_GLOW_COLOR));
                    hexInput.setSelection(hexInput.getText().length());
                    suppressTextWatch[0] = false;
                    preview.updateGlow(stateIntensity[0], stateColor[0]);
                    refreshPresetRings.run();
                }
            });
            btnRow.addView(resetBtn);

            View spacer = new View(ctx);
            btnRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

            TextView cancelBtn = new TextView(ctx);
            cancelBtn.setText("Cancel");
            cancelBtn.setTextColor(0xCCFFFFFF);
            cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            cancelBtn.setPadding(dp(ctx, 14f), dp(ctx, 8f), dp(ctx, 14f), dp(ctx, 8f));
            cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dialog.dismiss(); }
            });
            btnRow.addView(cancelBtn);

            TextView applyBtn = new TextView(ctx);
            applyBtn.setText("Apply");
            applyBtn.setTextColor(0xFF0B0C10);
            applyBtn.setTypeface(Typeface.DEFAULT_BOLD);
            applyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            applyBtn.setPadding(dp(ctx, 18f), dp(ctx, 8f), dp(ctx, 18f), dp(ctx, 8f));
            GradientDrawable applyBg = new GradientDrawable();
            applyBg.setCornerRadius(16f * d);
            applyBg.setColor(BRAND_ORANGE);
            applyBtn.setBackground(applyBg);
            LinearLayout.LayoutParams apLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            apLp.leftMargin = dp(ctx, 6f);
            applyBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Integer parsed = parseHexColorSafe(hexInput.getText().toString());
                    if (parsed == null) {
                        hexErrorTv.setVisibility(View.VISIBLE);
                        return;
                    }
                    stateColor[0] = parsed.intValue();
                    setPosterGlowConfig(ctx, stateIntensity[0], stateColor[0]);
                    String summary = formatPosterGlowSummary(stateIntensity[0], stateColor[0]);
                    Drawable updatedIcon = null;
                    try {
                        updatedIcon = createPosterGlowIconDrawable(ctx, 24, stateColor[0]);
                    } catch (Throwable ignored) {}
                    if (liveSummaryTv != null) {
                        liveSummaryTv.setText(summary);
                    }
                    if (liveIconIv != null && updatedIcon != null) {
                        liveIconIv.setImageDrawable(updatedIcon);
                    }
                    if (prefObj != null) {
                        try {
                            setFieldValue(prefObj, "i", summary);
                            if (updatedIcon != null) {
                                setFieldValue(prefObj, "k", updatedIcon);
                            }
                            try {
                                prefObj.getClass().getMethod("j").invoke(prefObj);
                            } catch (Throwable ignoredJ) {
                                try {
                                    Method notify = prefObj.getClass().getDeclaredMethod("g");
                                    notify.setAccessible(true);
                                    notify.invoke(prefObj);
                                } catch (Throwable ignoredG) {}
                            }
                        } catch (Throwable ignored) {}
                    }
                    Toast.makeText(
                            ctx,
                            "Poster Glow: " + summary,
                            Toast.LENGTH_SHORT
                    ).show();
                    dialog.dismiss();
                    Object maybeAct = invokeZeroArg(fragmentObj, "getActivity");
                    Activity act = (maybeAct instanceof Activity) ? (Activity) maybeAct : findActivity(ctx);
                    if (act != null && act.getWindow() != null && act.getWindow().getDecorView() != null) {
                        act.getWindow().getDecorView().postInvalidate();
                    }
                }
            });
            btnRow.addView(applyBtn, apLp);
            card.addView(btnRow);

            dialog.setContentView(card);
            if (dialog.getWindow() != null) {
                int maxW = Math.min(dp(ctx, 340f), ctx.getResources().getDisplayMetrics().widthPixels - dp(ctx, 36f));
                dialog.getWindow().setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            dialog.show();
        } catch (Throwable t) {
            android.util.Log.w(TAG, "showPosterGlowDialog failed", t);
        }
    }

    private static Object[] findGroupAndPrefByTitle(Object group, String targetTitle) {
        if (group == null || targetTitle == null) return null;
        try {
            Object listObj = getFieldValue(group, "P");
            if (listObj instanceof List) {
                List<?> list = (List<?>) listObj;
                for (Object item : list) {
                    if (item == null) continue;
                    Object titleObj = getFieldValue(item, "h");
                    if (titleObj != null && targetTitle.equalsIgnoreCase(titleObj.toString().trim())) {
                        return new Object[] { group, item };
                    }
                    Object[] nested = findGroupAndPrefByTitle(item, targetTitle);
                    if (nested != null) return nested;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static String getDownloadLocationKey(Context ctx) {
        if (ctx == null) return "internal";
        try {
            return ctx.getSharedPreferences("liquid_glass_prefs", Context.MODE_PRIVATE)
                    .getString("download_location", "internal");
        } catch (Throwable ignored) {
            return "internal";
        }
    }

    private static String getDownloadLocationLabel(Context ctx) {
        String key = getDownloadLocationKey(ctx);
        if ("sdcard".equals(key)) return "SD Card";
        if ("otg".equals(key)) return "OTG / USB";
        return "Internal Storage";
    }

    private static void showDownloadLocationDialog(final Context ctx, final Object prefObj) {
        try {
            final float d = ctx.getResources().getDisplayMetrics().density;
            final android.app.Dialog dialog = new android.app.Dialog(ctx);
            dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            int pad = Math.round(18f * d);
            root.setPadding(pad, pad, pad, pad);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            bg.setColor(Color.argb(128, 18, 22, 32)); // 50% transparency
            bg.setCornerRadius(24f * d);
            bg.setStroke(Math.max(1, Math.round(1.0f * d)), Color.argb(100, 255, 255, 255));
            root.setBackground(bg);

            TextView title = new TextView(ctx);
            title.setText("Download Location");
            title.setTextColor(Color.WHITE);
            title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18f);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            title.setPadding(0, 0, 0, Math.round(12f * d));
            root.addView(title);

            final String current = getDownloadLocationKey(ctx);
            final String[] keys = { "internal", "sdcard", "otg" };
            final String[] labels = { "Internal Storage", "SD Card", "OTG / USB" };

            for (int i = 0; i < keys.length; i++) {
                final String k = keys[i];
                final String lbl = labels[i];
                TextView row = new TextView(ctx);
                boolean selected = k.equals(current);
                row.setText((selected ? "●  " : "○  ") + lbl);
                row.setTextColor(selected ? Color.parseColor("#F47521") : Color.WHITE);
                row.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15.5f);
                row.setPadding(Math.round(12f * d), Math.round(12f * d), Math.round(12f * d), Math.round(12f * d));
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ctx.getSharedPreferences("liquid_glass_prefs", Context.MODE_PRIVATE)
                                .edit().putString("download_location", k).apply();
                        try {
                            setFieldValue(prefObj, "i", lbl);
                            Method notifyChanged = prefObj.getClass().getMethod("j");
                            notifyChanged.invoke(prefObj);
                        } catch (Throwable ignored) {}
                        Toast.makeText(ctx, "Download Location: " + lbl, Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }
                });
                root.addView(row);
            }

            dialog.setContentView(root);
            dialog.show();
            if (dialog.getWindow() != null) {
                int w = Math.min(Math.round(300f * d), ctx.getResources().getDisplayMetrics().widthPixels - Math.round(48f * d));
                dialog.getWindow().setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "showDownloadLocationDialog failed", t);
        }
    }

    @SuppressWarnings("unchecked")
    private static void attachChildToGroup(Object group, Object child, Object prefManager) {
        try {
            List<Object> children = (List<Object>) getFieldValue(group, "V");
            if (children != null && !children.contains(child)) {
                children.add(child);
            }
            setFieldValue(child, "I", group);
            if (prefManager != null) {
                Class<?> pmCls = prefManager.getClass();
                Method jMethod = findMethod(child.getClass(), "j", pmCls);
                if (jMethod != null) {
                    jMethod.invoke(child, prefManager);
                }
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "attachChildToGroup failed", t);
        }
    }

    @SuppressWarnings("unchecked")
    private static Object findPreferenceInGroup(Object group, String key) {
        if (group == null || key == null) return null;
        try {
            Object ownKey = getFieldValue(group, "l");
            if (key.equals(ownKey)) return group;
            Object childrenObj = getFieldValue(group, "V");
            if (childrenObj instanceof List<?>) {
                for (Object c : (List<Object>) childrenObj) {
                    Object found = findPreferenceInGroup(c, key);
                    if (found != null) return found;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    @SuppressWarnings("unchecked")
    private static boolean containsPreference(Object group, Object target) {
        if (group == null || target == null) return false;
        if (group == target) return true;
        try {
            Object childrenObj = getFieldValue(group, "V");
            if (childrenObj instanceof List<?>) {
                for (Object c : (List<Object>) childrenObj) {
                    if (containsPreference(c, target)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static Object findSampleRegularPreference(List<Object> topList, Object prefPin) {
        for (Object item : topList) {
            if (item == null || item == prefPin) continue;
            String name = item.getClass().getName();
            if (!name.contains("Category") && !name.contains("Switch")) {
                return item;
            }
        }
        return null;
    }

    private static Field findField(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    public static Object getFieldValue(Object target, String name) {
        if (target == null) return null;
        try {
            Field f = findField(target.getClass(), name);
            return f != null ? f.get(target) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    public static Object invokeZeroArg(Object target, String name) {
        if (target == null) return null;
        try {
            Method m = findMethod(target.getClass(), name);
            return m != null ? m.invoke(target) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    static void setFieldValue(Object target, String name, Object val) {
        if (target == null) return;
        try {
            Field f = findField(target.getClass(), name);
            if (f != null) f.set(target, val);
        } catch (Throwable ignored) {}
    }

    private static int getIntField(Object target, String name, int fallback) {
        if (target == null) return fallback;
        try {
            Field f = findField(target.getClass(), name);
            return f != null ? f.getInt(target) : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static void setIntField(Object target, String name, int val) {
        if (target == null) return;
        try {
            Field f = findField(target.getClass(), name);
            if (f != null) f.setInt(target, val);
        } catch (Throwable ignored) {}
    }

    private static boolean getBooleanField(Object target, String name, boolean fallback) {
        if (target == null) return fallback;
        try {
            Field f = findField(target.getClass(), name);
            return f != null ? f.getBoolean(target) : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static void setBooleanField(Object target, String name, boolean val) {
        if (target == null) return;
        try {
            Field f = findField(target.getClass(), name);
            if (f != null) f.setBoolean(target, val);
        } catch (Throwable ignored) {}
    }

    private static void invokeBooleanMethod(Object target, String name, boolean val) {
        if (target == null) return;
        try {
            Method m = findMethod(target.getClass(), name, boolean.class);
            if (m != null) m.invoke(target, Boolean.valueOf(val));
        } catch (Throwable ignored) {}
    }

    // ==========================================
    // Hierarchy & Tab Styling Helpers
    // ==========================================

    private static View findCastMiniController(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child.getClass().getName().contains("CastMiniControllerLayout")) {
                return child;
            }
        }
        return null;
    }

    private static void updateCastMiniMargin(View castMini, int bottomMarginPx) {
        ViewGroup.LayoutParams raw = castMini.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            int target = (castMini.getVisibility() == View.VISIBLE) ? bottomMarginPx : 0;
            if (lp.bottomMargin != target) {
                lp.bottomMargin = target;
                castMini.setLayoutParams(lp);
            }
        }
    }

    private static LiquidGlassDockContainer findDockInActivity(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return null;
        return findDockRecursive((ViewGroup) decor);
    }

    private static LiquidGlassDockContainer findDockRecursive(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View c = root.getChildAt(i);
            if (c instanceof LiquidGlassDockContainer) {
                return (LiquidGlassDockContainer) c;
            }
            if (c instanceof ViewGroup) {
                LiquidGlassDockContainer found = findDockRecursive((ViewGroup) c);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean isSelfOrAncestor(View candidate, View target) {
        if (candidate == null || target == null) return false;
        if (candidate == target) return true;
        ViewParent p = target.getParent();
        while (p instanceof View) {
            if (p == candidate) return true;
            p = p.getParent();
        }
        return false;
    }

    private static final java.util.WeakHashMap<Object, Object> sZeroBottomPvCache =
            new java.util.WeakHashMap<Object, Object>();

    /**
     * Strips bottom padding from a Compose Modifier chain (PaddingValuesElement / PaddingElement)
     * while preserving top, start, end, and statusBarsPadding() untouched.
     * Used by TabHostContent (Llt0/f3) so all tabs render edge-to-edge behind the floating glass dock.
     */
    public static Object stripComposeBottomPadding(Object modifier) {
        if (!isLiquidGlassEnabledCached() || modifier == null) return modifier;
        try {
            return stripComposeBottomPaddingRec(modifier, 0);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "stripComposeBottomPadding failed", t);
            return modifier;
        }
    }

    private static Object stripComposeBottomPaddingRec(Object mod, int depth) throws Exception {
        if (mod == null || depth > 24) return mod;
        Class<?> cls = mod.getClass();
        String name = cls.getName();

        // CombinedModifier (androidx.compose.ui.a): fields a (outer), b (inner)
        if ("androidx.compose.ui.a".equals(name)) {
            Object outer = getFieldValue(mod, "a");
            Object inner = getFieldValue(mod, "b");
            Object newOuter = stripComposeBottomPaddingRec(outer, depth + 1);
            Object newInner = stripComposeBottomPaddingRec(inner, depth + 1);
            if (newOuter == outer && newInner == inner) return mod;
            Class<?> modIface = Class.forName("androidx.compose.ui.d", false, cls.getClassLoader());
            Constructor<?> ctor = cls.getConstructor(modIface, modIface);
            return ctor.newInstance(newOuter, newInner);
        }

        // PaddingValuesElement: field a is Lc0/s1; (a()=bottom, b(dir)=left, c()=top, d(dir)=right)
        if ("androidx.compose.foundation.layout.PaddingValuesElement".equals(name)) {
            final Object pv = getFieldValue(mod, "a");
            if (pv == null) return mod;
            Object cached;
            synchronized (sZeroBottomPvCache) {
                cached = sZeroBottomPvCache.get(pv);
            }
            ClassLoader cl = cls.getClassLoader();
            Class<?> s1Cls = Class.forName("c0.s1", false, cl);
            if (cached == null) {
                cached = java.lang.reflect.Proxy.newProxyInstance(
                        cl,
                        new Class<?>[] { s1Cls },
                        new java.lang.reflect.InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                                String mn = method.getName();
                                if ("a".equals(mn) && (args == null || args.length == 0)) {
                                    return Float.valueOf(0f);
                                }
                                if ("equals".equals(mn) && args != null && args.length == 1) {
                                    return Boolean.valueOf(proxy == args[0]);
                                }
                                if ("hashCode".equals(mn) && (args == null || args.length == 0)) {
                                    return Integer.valueOf(System.identityHashCode(proxy));
                                }
                                if ("toString".equals(mn) && (args == null || args.length == 0)) {
                                    return "ZeroBottomPadding(" + pv + ")";
                                }
                                return method.invoke(pv, args);
                            }
                        }
                );
                synchronized (sZeroBottomPvCache) {
                    sZeroBottomPvCache.put(pv, cached);
                }
            }
            Class<?> modIface = Class.forName("androidx.compose.ui.d", false, cl);
            Class<?> companionCls = Class.forName("androidx.compose.ui.d$a", false, cl);
            Object emptyMod = companionCls.getField("a").get(null);
            Class<?> gCls = Class.forName("androidx.compose.foundation.layout.g", false, cl);
            Method eMethod = gCls.getMethod("e", modIface, s1Cls);
            return eMethod.invoke(null, emptyMod, cached);
        }

        // PaddingElement: float fields a=start, b=top, c=end, d=bottom
        if ("androidx.compose.foundation.layout.PaddingElement".equals(name)) {
            Field dField = findField(cls, "d");
            if (dField != null && dField.getFloat(mod) != 0f) {
                float start = findField(cls, "a").getFloat(mod);
                float top = findField(cls, "b").getFloat(mod);
                float end = findField(cls, "c").getFloat(mod);
                if (Float.isNaN(start) || start < 0f) start = 0f;
                if (Float.isNaN(top) || top < 0f) top = 0f;
                if (Float.isNaN(end) || end < 0f) end = 0f;
                ClassLoader cl = cls.getClassLoader();
                Class<?> modIface = Class.forName("androidx.compose.ui.d", false, cl);
                Class<?> companionCls = Class.forName("androidx.compose.ui.d$a", false, cl);
                Object emptyMod = companionCls.getField("a").get(null);
                Class<?> gCls = Class.forName("androidx.compose.foundation.layout.g", false, cl);
                Method jMethod = gCls.getMethod("j", modIface, float.class, float.class, float.class, float.class, int.class);
                return jMethod.invoke(null, emptyMod, Float.valueOf(start), Float.valueOf(top), Float.valueOf(end), Float.valueOf(0f), Integer.valueOf(0));
            }
        }
        return mod;
    }

    private static boolean overlapsInWindow(View candidate, View target) {
        if (candidate == null || target == null) return false;
        if (candidate.getWidth() <= 0 || candidate.getHeight() <= 0) return false;
        if (target.getWidth() <= 0 || target.getHeight() <= 0) return true;
        int[] cLoc = new int[2];
        int[] tLoc = new int[2];
        candidate.getLocationInWindow(cLoc);
        target.getLocationInWindow(tLoc);
        int cLeft = cLoc[0];
        int cTop = cLoc[1];
        int cRight = cLeft + candidate.getWidth();
        int cBot = cTop + candidate.getHeight();
        int tLeft = tLoc[0];
        int tTop = tLoc[1];
        int tRight = tLeft + target.getWidth();
        int tBot = tTop + target.getHeight();
        return cRight > tLeft && cLeft < tRight && cBot > tTop && cTop < tBot;
    }

    private static View findComposeBackdropSource(View dockView) {
        if (dockView == null) return null;
        View root = dockView.getRootView();
        if (root == null) return null;

        // Prefer Crunchyroll's overlay/nav-host FragmentContainerView when valid and overlapping dockView.
        // In 3.132.2: 0x7f0b0725 = main_overlay_fragment_container, 0x7f0b07da = nav_host_fragment_container
        // (0x7f0b0731 shifted to match_parent).
        int[] candidateIds = new int[] { 0x7f0b0725, 0x7f0b07da };
        for (int cid : candidateIds) {
            View primary = root.findViewById(cid);
            if (primary != null
                    && primary.getVisibility() == View.VISIBLE
                    && primary.getClass().getName().contains("FragmentContainerView")
                    && !isSelfOrAncestor(primary, dockView)
                    && overlapsInWindow(primary, dockView)) {
                return primary;
            }
        }
        View[] best = new View[2]; // [0] = best FragmentContainerView, [1] = best ComposeView/content container
        int[] bestArea = new int[2];
        findBestOverlappingBackdrop(root, dockView, best, bestArea);
        return best[0] != null ? best[0] : best[1];
    }

    private static void findBestOverlappingBackdrop(View node, View dockView, View[] best, int[] bestArea) {
        if (node == null || node == dockView || node.getVisibility() != View.VISIBLE) return;
        if (isSelfOrAncestor(node, dockView)) {
            if (node instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) node;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    findBestOverlappingBackdrop(vg.getChildAt(i), dockView, best, bestArea);
                }
            }
            return;
        }
        String clsName = node.getClass().getName();
        int area = node.getWidth() * node.getHeight();
        if (area > 0 && overlapsInWindow(node, dockView)) {
            if (clsName.contains("FragmentContainerView")) {
                if (area > bestArea[0]) {
                    bestArea[0] = area;
                    best[0] = node;
                }
            } else if (clsName.contains("ComposeView") && area > bestArea[1]) {
                bestArea[1] = area;
                best[1] = node;
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                findBestOverlappingBackdrop(vg.getChildAt(i), dockView, best, bestArea);
            }
        }
    }

    private static int resolveVisualIndexForTabKey(ViewGroup bottomBar, int tabKey) {
        List<View> visible = collectVisibleTabItems(bottomBar);
        if (visible.isEmpty()) return -1;
        try {
            Field bField = bottomBar.getClass().getField("b");
            Object mapObj = bField.get(bottomBar);
            if (mapObj instanceof Map<?, ?>) {
                Object targetView = ((Map<?, ?>) mapObj).get(Integer.valueOf(tabKey));
                if (targetView instanceof View) {
                    int idx = visible.indexOf(targetView);
                    if (idx >= 0) return idx;
                }
            }
        } catch (Throwable ignored) {}
        if (tabKey >= 0 && tabKey < visible.size()) {
            return tabKey;
        }
        if (tabKey == 4) {
            return visible.size() - 1;
        }
        return -1;
    }

    private static List<View> collectVisibleTabItems(ViewGroup bottomBar) {
        List<View> items = new ArrayList<View>();
        ViewGroup row = bottomBar;
        if (bottomBar.getChildCount() > 0 && bottomBar.getChildAt(0) instanceof ViewGroup) {
            View first = bottomBar.getChildAt(0);
            if (!first.getClass().getName().endsWith("BottomNavigationTabItemLayout")) {
                row = (ViewGroup) first;
            }
        }
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE
                    && child.getClass().getName().endsWith("BottomNavigationTabItemLayout")) {
                items.add(child);
            }
        }
        return items;
    }

    private static boolean isAccountTabItem(ViewGroup bottomBar, View tabItem, int visualIndex, int totalVisible) {
        try {
            Field bField = bottomBar.getClass().getField("b");
            Object mapObj = bField.get(bottomBar);
            if (mapObj instanceof Map<?, ?>) {
                Object settingsView = ((Map<?, ?>) mapObj).get(Integer.valueOf(4));
                if (settingsView == tabItem) return true;
            }
        } catch (Throwable ignored) {}
        return visualIndex == totalVisible - 1;
    }

    private static void styleVisibleTabs(ViewGroup bottomBar, int selectedVisualIndex, boolean animateIconScale) {
        List<View> tabs = collectVisibleTabItems(bottomBar);
        int count = tabs.size();
        for (int i = 0; i < count; i++) {
            View tab = tabs.get(i);
            boolean selected = (i == selectedVisualIndex);
            boolean isAccount = isAccountTabItem(bottomBar, tab, i, count);
            styleSingleTabItem(tab, selected, isAccount, animateIconScale);
        }
    }

    private static void styleSingleTabItem(View tabView, boolean selected, boolean isAccount, boolean animateScale) {
        tabView.setBackground(null);
        // Tighter vertical padding for compact YouTube-style pill dock
        int padTop = dp(tabView.getContext(), 6);
        int padBottom = dp(tabView.getContext(), 6);
        tabView.setPadding(dp(tabView.getContext(), 2), padTop, dp(tabView.getContext(), 2), padBottom);
        if (tabView instanceof LinearLayout) {
            ((LinearLayout) tabView).setGravity(Gravity.CENTER);
        }

        // If first child is ConstraintLayout from bottom_navigation_tab_item, compact its padding too
        if (tabView instanceof ViewGroup && ((ViewGroup) tabView).getChildCount() > 0) {
            View inner = ((ViewGroup) tabView).getChildAt(0);
            inner.setPadding(0, dp(tabView.getContext(), 2), 0, dp(tabView.getContext(), 2));
            inner.setBackground(null);
        }

        ImageView icon = findIconImageView(tabView);
        TextView label = findTabLabelView(tabView);
        boolean glassOn = isLiquidGlassEnabledCached();
        LiquidGlassNavBarStyle.Config stCfg = LiquidGlassNavBarStyle.getCachedConfig(tabView.getContext());
        int micaC = (stCfg.styleId == LiquidGlassNavBarStyle.STYLE_MICA)
                ? LiquidGlassNavBarStyle.resolveMicaColor(tabView.getContext()) : 0;
        boolean lightSurf = glassOn && LiquidGlassNavBarStyle.GlassStyleRenderer.isEffectiveLightSurface(stCfg, micaC, sCurrentAdaptiveLuma);
        int activeCol = (stCfg.styleId == LiquidGlassNavBarStyle.STYLE_TINTED_STAINED && !lightSurf)
                ? 0xFFFFFFFF : BRAND_ORANGE;
        int inactiveIconCol = lightSurf ? 0xCC181B24 : 0xCCFFFFFF;
        int inactiveTextCol = lightSurf ? 0xCC181B24 : 0xB8FFFFFF;

        if (isAccount) {
            applyAccountTabStyle(tabView, selected);
        } else if (icon != null) {
            int tintColor = glassOn
                    ? (selected ? activeCol : inactiveIconCol)
                    : (selected ? 0xFFFF640A : 0xFFA0A0A0);
            icon.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
            icon.setImageTintList(ColorStateList.valueOf(tintColor));
            icon.setAlpha(1.0f);
        }

        if (icon != null) {
            float targetScale = (glassOn && selected) ? 1.08f : 1.0f;
            if (animateScale) {
                icon.animate()
                        .scaleX(targetScale)
                        .scaleY(targetScale)
                        .setDuration(280L)
                        .setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f))
                        .start();
            } else {
                icon.setScaleX(targetScale);
                icon.setScaleY(targetScale);
            }
        }

        if (label != null) {
            int textColor = glassOn
                    ? (selected ? activeCol : inactiveTextCol)
                    : (selected ? 0xFFFF640A : 0xFFA0A0A0);
            label.setTextColor(textColor);
            label.setTypeface(Typeface.create(Typeface.DEFAULT, selected ? Typeface.BOLD : Typeface.NORMAL));
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            label.setMaxLines(1);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            boolean useShadow = glassOn && !lightSurf;
            label.setShadowLayer(useShadow ? 3.0f : 0f, 0f, useShadow ? 1.0f : 0f, useShadow ? 0x66000000 : 0);
        }
    }

    private static void applyAccountTabStyle(View tabView, boolean selected) {
        if (!LiquidGlassFeatures.isNavAccountAvatarStyle()) return;
        ImageView icon = findIconImageView(tabView);
        TextView label = findTabLabelView(tabView);
        boolean glassOn = isLiquidGlassEnabledCached();
        LiquidGlassNavBarStyle.Config stCfg = LiquidGlassNavBarStyle.getCachedConfig(tabView.getContext());
        int micaC = (stCfg.styleId == LiquidGlassNavBarStyle.STYLE_MICA)
                ? LiquidGlassNavBarStyle.resolveMicaColor(tabView.getContext()) : 0;
        boolean lightSurf = glassOn && LiquidGlassNavBarStyle.GlassStyleRenderer.isEffectiveLightSurface(stCfg, micaC, sCurrentAdaptiveLuma);
        if (icon != null) {
            // CRITICAL: Keep Account profile photo full-color (clear any tint)
            icon.clearColorFilter();
            icon.setImageTintList(null);
            icon.setAlpha(selected ? 1.0f : 0.90f);

            int pad = dp(tabView.getContext(), 1.5f);
            icon.setPadding(pad, pad, pad, pad);
            GradientDrawable ring = new GradientDrawable();
            ring.setShape(GradientDrawable.OVAL);
            ring.setColor(Color.TRANSPARENT);
            ring.setStroke(dp(tabView.getContext(), selected ? 1.6f : 1.0f),
                    selected ? (glassOn ? 0xCCF47521 : 0xF0FFFFFF) : (lightSurf ? 0x55181B24 : 0x48FFFFFF));
            icon.setBackground(ring);
        }
        if (label != null) {
            int selCol = glassOn ? ((stCfg.styleId == LiquidGlassNavBarStyle.STYLE_TINTED_STAINED && !lightSurf) ? 0xFFFFFFFF : BRAND_ORANGE) : 0xFFFFFFFF;
            int unselCol = lightSurf ? 0xCC181B24 : 0xB8FFFFFF;
            label.setTextColor(selected ? selCol : unselCol);
            label.setTypeface(Typeface.create(Typeface.DEFAULT, selected ? Typeface.BOLD : Typeface.NORMAL));
            boolean useShadow = glassOn && !lightSurf;
            label.setShadowLayer(useShadow ? 3.0f : 0f, 0f, useShadow ? 1.0f : 0f, useShadow ? 0x66000000 : 0);
        }
    }

    private static ImageView findIconImageView(View root) {
        List<ImageView> images = new ArrayList<ImageView>();
        collectViewsByType(root, ImageView.class, images);
        if (images.isEmpty()) return null;
        // Larger ImageView (24dp vs 12dp notification badge) is always the main tab icon/avatar
        ImageView best = images.get(0);
        for (int i = 1; i < images.size(); i++) {
            ImageView iv = images.get(i);
            int bestSize = best.getLayoutParams() != null ? best.getLayoutParams().width : 0;
            int ivSize = iv.getLayoutParams() != null ? iv.getLayoutParams().width : 0;
            if (ivSize > bestSize) {
                best = iv;
            }
        }
        return best;
    }

    private static TextView findTabLabelView(View root) {
        List<TextView> texts = new ArrayList<TextView>();
        collectViewsByType(root, TextView.class, texts);
        return texts.isEmpty() ? null : texts.get(0);
    }

    private static <T extends View> void collectViewsByType(View root, Class<T> cls, List<T> out) {
        if (cls.isInstance(root)) {
            out.add(cls.cast(root));
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectViewsByType(vg.getChildAt(i), cls, out);
            }
        }
    }

    private static int extractBottomNavInset(View view, WindowInsets insets) {
        // Avoid double-padding if android.R.id.content already applied 3-button nav bottom padding
        if (view != null && view.getId() != android.R.id.content) {
            try {
                View root = view.getRootView();
                if (root != null) {
                    View content = root.findViewById(android.R.id.content);
                    if (content != null) {
                        Object applied = content.getTag(TAG_THREE_BTN_INSET_APPLIED);
                        if (applied instanceof Integer && ((Integer) applied).intValue() > 0) {
                            return 0;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        int inset = 0;
        if (insets != null) {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets nav = insets.getInsets(WindowInsets.Type.navigationBars());
                inset = Math.max(nav.bottom, insets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()).bottom);
            } else {
                inset = insets.getSystemWindowInsetBottom();
            }
        }
        if (inset == 0 && view != null) {
            try {
                WindowInsets rootInsets = view.getRootWindowInsets();
                if (rootInsets != null) {
                    if (Build.VERSION.SDK_INT >= 30) {
                        android.graphics.Insets nav = rootInsets.getInsetsIgnoringVisibility(
                                WindowInsets.Type.navigationBars());
                        inset = Math.max(inset, nav.bottom);
                    } else {
                        inset = Math.max(inset, rootInsets.getSystemWindowInsetBottom());
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (inset == 0 && view != null) {
            try {
                Context ctx = view.getContext();
                int mode = android.provider.Settings.Secure.getInt(
                        ctx.getContentResolver(), "navigation_mode", -1);
                if (mode == 0 || mode == 1) {
                    int resId = ctx.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
                    if (resId > 0) {
                        inset = ctx.getResources().getDimensionPixelSize(resId);
                    }
                }
            } catch (Throwable ignored) {}
        }
        return inset;
    }

    private static int computeDockHorizontalMargin(Context ctx) {
        int screenWidth = ctx.getResources().getDisplayMetrics().widthPixels;
        int minSide = dp(ctx, 8);
        int maxPillWidth = dp(ctx, 480);
        if (screenWidth - (2 * minSide) > maxPillWidth) {
            return (screenWidth - maxPillWidth) / 2;
        }
        return minSide;
    }

    public static int dp(Context ctx, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    public static float dpf(Context ctx, float dp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    // ==========================================
    // Genuine Liquid Glass Floating Dock Container
    // ==========================================

    public static class LiquidGlassDockContainer extends FrameLayout {
        private final boolean hostsViewTabs;
        private View backdropSource;
        private ViewGroup boundBottomBar;

        private int selectedVisualIndex = 0;
        private int composeTabCount = 5;
        private float animatedCapsuleCenterX = -1f;
        private float animatedCapsuleWidth = -1f;
        private float capsuleGlowBoost = 0f;
        private float capsuleLift = 0f;          // 0 = resting inside bar, 1 = fully inflated & lifted above/below
        private float capsuleStretchX = 0f;      // legacy stretch fallback (driven cleanly by dual-edge spring)
        // Dual-edge liquid-mercury spring state (leading edge shoots ahead, trailing edge stretches & catches up)
        private float springLeft = -1f;
        private float springRight = -1f;
        private float springLeftVel = 0f;
        private float springRightVel = 0f;
        private float springTargetLeft = -1f;
        private float springTargetRight = -1f;
        private float springLiftTarget = 0f;
        private float springLiftVel = 0f;
        private long springLastNs = 0L;
        private ValueAnimator springDriver = null;
        private boolean springHoldOpen = false;
        private boolean isDraggingCapsule = false;
        private int dragHoveredTab = -1;
        private int settlingTargetTab = -1;
        private boolean capsuleAnimating = false;
        private ValueAnimator capsuleAnimator;
        private ValueAnimator liftAnimator;
        private WeakReference<FloatingLensOverlayView> lensOverlayRef = null;
        private final RectF liveLensRect = new RectF();
        private final int[] tmpDockLoc = new int[2];
        private final int[] tmpOverlayLoc = new int[2];

        private boolean backdropDirty = true;
        private boolean selfAnimationFrame = false;
        private long lastCaptureMs = 0L;

        private final Path pillClipPath = new Path();
        private final RectF pillRect = new RectF();
        private final RectF capsuleRect = new RectF();
        private final RectF innerBorderRect = new RectF();

        private final Paint outerShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint smokyBodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint topSheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimOuterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Paint capsuleShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Customizable 12-style glass renderer + subtle ambient shimmer animator
        private final LiquidGlassNavBarStyle.GlassStyleRenderer styleRenderer =
                new LiquidGlassNavBarStyle.GlassStyleRenderer();
        private float ambientPhase = 0f;
        private ValueAnimator ambientAnimator = null;
        private int lastAppliedConfigHash = -1;
        private int lastAppliedBlurVal = -1;
        private int lastAppliedCornerVal = -1;
        private int lastDynamicShaderSig = 0;
        private boolean backdropSuppressDraw = false;
        private long lastBlackProbeMs = 0L;
        private View lastBlackProbeSrc = null;
        private Bitmap probeBitmap = null;
        private Canvas probeCanvas = null;
        private final int[] probePixels = new int[64];
        private String lastDockDiag = "";

        // Video-faithful Liquid Glass state:
        // 1) Virtual specular light driven by device tilt (gravity / accelerometer)
        private SensorManager sensorManager = null;
        private Sensor tiltSensor = null;
        private boolean tiltRegistered = false;
        private float tiltX = 0f;          // -1..1
        private float tiltY = -0.45f;      // -1..1 (natural phone holding angle)
        private long lastTiltUiMs = 0L;
        private final SensorEventListener tiltListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                if (event == null || event.values == null || event.values.length < 2) return;
                float nx = Math.max(-1f, Math.min(1f, -event.values[0] / 7.5f));
                float ny = Math.max(-1f, Math.min(1f, (event.values[1] - 4.5f) / 7.5f));
                tiltX += (nx - tiltX) * 0.14f;
                tiltY += (ny - tiltY) * 0.14f;
                long now = SystemClock.uptimeMillis();
                if (now - lastTiltUiMs >= 33L) {
                    lastTiltUiMs = now;
                    selfAnimationFrame = true;
                    LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
                    if (isLiquidGlassEnabledCached() && cfg.styleId == LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS
                            && cfg.reflection > 8) {
                        invalidate();
                    }
                }
            }
            @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
        };

        // 2) Interactive internal under-finger light illumination
        private float touchLocalX = -1f;
        private float touchLocalY = -1f;
        private float touchGlow = 0f;
        private ValueAnimator touchGlowAnimator = null;

        // 3) Optical formation reveal animation (0 -> 1 bending ramp on appear / style switch)
        private float formationProgress = 1f;
        private ValueAnimator formationAnimator = null;
        private int lastFormationStyleId = -1;

        // 4) Adaptive luminance & busyness (text density) sampling (cycle-free)
        private float adaptiveLuma = 0.20f;
        private float adaptiveBusy = 0.0f;
        private boolean adaptiveIsLight = false;
        private long lastStripSampleMs = 0L;
        private boolean stripSamplePending = false;
        private Bitmap adaptStripBitmap = null;
        private final int[] adaptStripPixels = new int[64];
        private final android.graphics.Rect adaptStripRect = new android.graphics.Rect();
        private final int[] adaptDockLoc = new int[2];

        // GPU RenderNode / RenderEffect / AGSL state (API 29+/31+/33+)
        private Object gpuBackdropNode = null;
        private boolean gpuBackdropRecorded = false;
        private int recordedW = 0;
        private int recordedH = 0;
        private int bleedPx = 0;

        // Software 1/4x StackBlur fallback buffer (API 26-30 or software canvas)
        private Bitmap blurBitmap = null;
        private Canvas blurCanvas = null;
        private BitmapShader blurShader = null;
        private BitmapShader refractEdgeShader = null;
        private final Matrix shaderMatrix = new Matrix();
        private final Matrix refractMatrix = new Matrix();
        private final Paint blurBitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint refractRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        private ViewTreeObserver observedVto = null;

        private final ViewTreeObserver.OnPreDrawListener preDrawListener = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                onBackdropPreDraw();
                return true;
            }
        };

        private final ViewTreeObserver.OnScrollChangedListener scrollChangedListener = new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                backdropDirty = true;
                postInvalidateOnAnimation();
            }
        };

        private final ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (!hostsViewTabs) {
                    ensureComposeFullScreenBackdrop(LiquidGlassDockContainer.this);
                }
                backdropDirty = true;
                invalidate();
            }
        };

        public LiquidGlassDockContainer(Context ctx, View backdropSource, boolean hostsViewTabs) {
            super(ctx);
            this.backdropSource = backdropSource;
            this.hostsViewTabs = hostsViewTabs;
            this.bleedPx = dp(ctx, 18);

            setWillNotDraw(false);
            setClipChildren(false);
            setClipToPadding(false);
            setLayerType(View.LAYER_TYPE_HARDWARE, null);
            setElevation(dpf(ctx, 6f));
            setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    int w = view.getWidth();
                    int h = view.getHeight();
                    if (w > 0 && h > 0) {
                        outline.setRoundRect(0, 0, w, h, h * 0.5f);
                    }
                }
            });
            setClipToOutline(false);

            initPaints();
            if (!hostsViewTabs && sComposeLastSelectedIndex >= 0) {
                selectedVisualIndex = sComposeLastSelectedIndex;
            } else if (hostsViewTabs && sLastSelectedVisualIndex >= 0) {
                selectedVisualIndex = sLastSelectedVisualIndex;
            }
        }

        private void initPaints() {
            outerShadowPaint.setColor(0x52000000);
            outerShadowPaint.setMaskFilter(new BlurMaskFilter(dpf(getContext(), 10f), BlurMaskFilter.Blur.NORMAL));

            rimOuterPaint.setStyle(Paint.Style.STROKE);
            rimOuterPaint.setStrokeWidth(dpf(getContext(), 1.25f));

            rimInnerPaint.setStyle(Paint.Style.STROKE);
            rimInnerPaint.setStrokeWidth(dpf(getContext(), 0.9f));

            capsuleShadowPaint.setColor(0x38000000);
            capsuleShadowPaint.setMaskFilter(new BlurMaskFilter(dpf(getContext(), 4f), BlurMaskFilter.Blur.NORMAL));

            capsuleBorderPaint.setStyle(Paint.Style.STROKE);
            capsuleBorderPaint.setStrokeWidth(dpf(getContext(), 1.0f));
        }

        public void bindBottomNavigationBarLayout(ViewGroup bottomBar) {
            this.boundBottomBar = bottomBar;
        }

        public ViewGroup getBoundBottomBar() {
            return boundBottomBar;
        }

        public View getBackdropSource() {
            return backdropSource;
        }

        public void attachBackdropSource(View source) {
            if (this.backdropSource == source) return;
            detachListeners();
            this.backdropSource = source;
            this.backdropDirty = true;
            attachListeners();
            scheduleSettleCaptures();
        }

        public void setComposeTabCount(int count) {
            if (this.composeTabCount != count) {
                this.composeTabCount = count;
                animatedCapsuleCenterX = -1f;
                invalidate();
            }
        }

        public int getSelectedVisualIndex() {
            return selectedVisualIndex;
        }

        public void snapToVisualIndex(int visualIndex) {
            this.selectedVisualIndex = visualIndex;
            if (hostsViewTabs) sLastSelectedVisualIndex = visualIndex;
            stopSpringDriver();
            animatedCapsuleCenterX = -1f;
            springLeft = -1f;
            springRight = -1f;
            springLeftVel = 0f;
            springRightVel = 0f;
            capsuleLift = 0f;
            springLiftTarget = 0f;
            springLiftVel = 0f;
            springHoldOpen = false;
            capsuleAnimating = false;
            hideLensOverlay();
            invalidate();
        }

        private void ensureSpringInitialized(float[] bounds) {
            if (bounds == null) return;
            float l = bounds[0] - bounds[1] * 0.5f;
            float r = bounds[0] + bounds[1] * 0.5f;
            if (springLeft < 0f || springRight <= springLeft) {
                springLeft = l;
                springRight = r;
                springLeftVel = 0f;
                springRightVel = 0f;
            }
            if (springTargetLeft < 0f || springTargetRight <= springTargetLeft) {
                springTargetLeft = l;
                springTargetRight = r;
            }
        }

        private void stopSpringDriver() {
            if (springDriver != null) {
                springDriver.cancel();
                springDriver = null;
            }
            springLastNs = 0L;
        }

        private void startSpringDriverIfNeeded() {
            if (springDriver != null && springDriver.isRunning()) return;
            springLastNs = System.nanoTime();
            springDriver = ValueAnimator.ofFloat(0f, 1f);
            springDriver.setDuration(1000L);
            springDriver.setRepeatCount(ValueAnimator.INFINITE);
            springDriver.setInterpolator(new android.view.animation.LinearInterpolator());
            springDriver.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator anim) {
                    long nowNs = System.nanoTime();
                    float dt = (springLastNs > 0L) ? ((nowNs - springLastNs) / 1_000_000_000f) : (1f / 60f);
                    springLastNs = nowNs;
                    dt = Math.max(0.001f, Math.min(0.032f, dt));
                    stepLiquidSpring(dt);
                }
            });
            springDriver.start();
        }

        private void stepLiquidSpring(float dt) {
            float curCx = (springLeft + springRight) * 0.5f;
            float tgtCx = (springTargetLeft + springTargetRight) * 0.5f;
            boolean movingRight = tgtCx >= curCx;

            // Asymmetric leading/trailing spring constants create true liquid-mercury elongation:
            // leading edge shoots ahead crisply, trailing edge drags elastically behind then catches up!
            float leadK = isDraggingCapsule ? 560f : 440f;
            float leadC = isDraggingCapsule ? 36f : 31f;
            float trailK = isDraggingCapsule ? 210f : 195f;
            float trailC = isDraggingCapsule ? 21f : 20f;

            float kL = movingRight ? trailK : leadK;
            float cL = movingRight ? trailC : leadC;
            float kR = movingRight ? leadK : trailK;
            float cR = movingRight ? leadC : trailC;

            // Sub-step twice for bulletproof stability at any refresh rate (60/90/120Hz)
            float hDt = dt * 0.5f;
            for (int s = 0; s < 2; s++) {
                float aL = (springTargetLeft - springLeft) * kL - springLeftVel * cL;
                springLeftVel += aL * hDt;
                springLeft += springLeftVel * hDt;

                float aR = (springTargetRight - springRight) * kR - springRightVel * cR;
                springRightVel += aR * hDt;
                springRight += springRightVel * hDt;

                float kLift = springHoldOpen ? 360f : 230f;
                float cLift = springHoldOpen ? 26f : 22f;
                float aLift = (springLiftTarget - capsuleLift) * kLift - springLiftVel * cLift;
                springLiftVel += aLift * hDt;
                capsuleLift = Math.max(0f, Math.min(1.08f, capsuleLift + springLiftVel * hDt));
            }

            // Guard minimum/maximum pill width so extreme flings never invert or explode
            float tgtW = Math.max(dpf(getContext(), 44f), springTargetRight - springTargetLeft);
            float minW = tgtW * 0.92f;
            float maxW = tgtW + dpf(getContext(), 132f);
            float curW = springRight - springLeft;
            if (curW < minW) {
                float mid = (springLeft + springRight) * 0.5f;
                springLeft = mid - minW * 0.5f;
                springRight = mid + minW * 0.5f;
            } else if (curW > maxW) {
                if (movingRight) {
                    springLeft = springRight - maxW;
                } else {
                    springRight = springLeft + maxW;
                }
            }

            // During a tap-glide (not dragging), lift peaks mid-flight then settles smoothly back down
            float distRem = Math.abs(tgtCx - ((springLeft + springRight) * 0.5f));
            if (!isDraggingCapsule && !springHoldOpen) {
                if (distRem > dpf(getContext(), 18f)) {
                    springLiftTarget = Math.max(springLiftTarget, 0.72f);
                } else {
                    springLiftTarget = 0f;
                }
            }

            animatedCapsuleCenterX = (springLeft + springRight) * 0.5f;
            animatedCapsuleWidth = Math.max(minW, springRight - springLeft);
            capsuleGlowBoost = Math.min(1f, capsuleLift);

            boolean settled = !isDraggingCapsule && !springHoldOpen
                    && Math.abs(springTargetLeft - springLeft) < 0.75f
                    && Math.abs(springTargetRight - springRight) < 0.75f
                    && Math.abs(springLeftVel) < 8f
                    && Math.abs(springRightVel) < 8f
                    && capsuleLift < 0.015f
                    && Math.abs(springLiftVel) < 0.08f;

            if (settled) {
                springLeft = springTargetLeft;
                springRight = springTargetRight;
                springLeftVel = 0f;
                springRightVel = 0f;
                capsuleLift = 0f;
                springLiftTarget = 0f;
                springLiftVel = 0f;
                animatedCapsuleCenterX = (springTargetLeft + springTargetRight) * 0.5f;
                animatedCapsuleWidth = springTargetRight - springTargetLeft;
                capsuleStretchX = 0f;
                capsuleGlowBoost = 0f;
                capsuleAnimating = false;
                selfAnimationFrame = false;
                settlingTargetTab = -1;
                stopSpringDriver();
                backdropDirty = true;
                hideLensOverlay();
                postInvalidateOnAnimation();
                return;
            }

            selfAnimationFrame = true;
            syncLensOverlay();
            postInvalidateOnAnimation();
        }

        public void animateToVisualIndex(int newVisualIndex) {
            int oldIdx = this.selectedVisualIndex;
            this.selectedVisualIndex = newVisualIndex;
            if (hostsViewTabs) {
                if (sLastSelectedVisualIndex >= 0 && sLastSelectedVisualIndex != newVisualIndex) {
                    oldIdx = sLastSelectedVisualIndex;
                }
                sLastSelectedVisualIndex = newVisualIndex;
            }

            float[] fromBounds = computeTabSlotBounds(oldIdx);
            float[] toBounds = computeTabSlotBounds(newVisualIndex);
            if (fromBounds == null || toBounds == null) {
                animatedCapsuleCenterX = -1f;
                springLeft = -1f;
                springRight = -1f;
                hideLensOverlay();
                invalidate();
                return;
            }

            if (capsuleAnimator != null) {
                capsuleAnimator.cancel();
            }
            if (liftAnimator != null) {
                liftAnimator.cancel();
            }

            ensureSpringInitialized(fromBounds);
            springTargetLeft = toBounds[0] - toBounds[1] * 0.5f;
            springTargetRight = toBounds[0] + toBounds[1] * 0.5f;
            float distPx = Math.abs(toBounds[0] - ((springLeft + springRight) * 0.5f));
            if (distPx < 1.5f && capsuleLift < 0.02f) {
                springLeft = springTargetLeft;
                springRight = springTargetRight;
                animatedCapsuleCenterX = toBounds[0];
                animatedCapsuleWidth = toBounds[1];
                capsuleGlowBoost = 0f;
                capsuleLift = 0f;
                capsuleAnimating = false;
                settlingTargetTab = -1;
                hideLensOverlay();
                postInvalidateOnAnimation();
                return;
            }

            FloatingLensOverlayView overlay = ensureLensOverlay();
            if (overlay != null) {
                overlay.preCaptureStrip(this);
            }

            springHoldOpen = false;
            springLiftTarget = Math.min(0.84f, Math.max(0.62f, distPx / dpf(getContext(), 170f)));
            settlingTargetTab = newVisualIndex;
            capsuleAnimating = true;
            startSpringDriverIfNeeded();
        }

        boolean isDraggingOrSettlingTo(int targetTab) {
            return isDraggingCapsule || settlingTargetTab == targetTab;
        }

        private int getCurrentTabCount() {
            if (hostsViewTabs && boundBottomBar != null) {
                return Math.max(1, collectVisibleTabItems(boundBottomBar).size());
            }
            return Math.max(1, composeTabCount);
        }

        private int findNearestTabIndex(float localX) {
            int count = getCurrentTabCount();
            int bestIdx = 0;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < count; i++) {
                float[] b = computeTabSlotBounds(i);
                if (b == null) continue;
                float d = Math.abs(localX - b[0]);
                if (d < bestDist) {
                    bestDist = d;
                    bestIdx = i;
                }
            }
            return bestIdx;
        }

        private float applyRubberBand(float x, float minX, float maxX, float maxOver) {
            if (x < minX) {
                float over = minX - x;
                return minX - maxOver * (float) Math.tanh(over / (maxOver * 2.1f));
            }
            if (x > maxX) {
                float over = x - maxX;
                return maxX + maxOver * (float) Math.tanh(over / (maxOver * 2.1f));
            }
            return x;
        }

        private void animateLiftTo(final float targetLift, long durationMs) {
            if (liftAnimator != null) {
                liftAnimator.cancel();
            }
            final float startLift = capsuleLift;
            if (Math.abs(targetLift - startLift) < 0.005f) {
                capsuleLift = targetLift;
                if (targetLift <= 0.005f && !capsuleAnimating && !isDraggingCapsule) {
                    hideLensOverlay();
                } else {
                    syncLensOverlay();
                }
                postInvalidateOnAnimation();
                return;
            }
            liftAnimator = ValueAnimator.ofFloat(startLift, targetLift);
            liftAnimator.setDuration(durationMs);
            liftAnimator.setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f));
            liftAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator anim) {
                    capsuleLift = (Float) anim.getAnimatedValue();
                    capsuleGlowBoost = Math.max(capsuleGlowBoost, capsuleLift * 0.8f);
                    syncLensOverlay();
                    postInvalidateOnAnimation();
                }
            });
            liftAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (capsuleLift <= 0.005f && !capsuleAnimating && !isDraggingCapsule) {
                        capsuleGlowBoost = 0f;
                        hideLensOverlay();
                    }
                }
            });
            liftAnimator.start();
        }

        void onTouchPressDown(float localX) {
            onTouchPressDown(localX, getHeight() * 0.5f);
        }

        void onTouchPressDown(float localX, float localY) {
            touchLocalX = localX;
            touchLocalY = localY;
            animateTouchGlowTo(1.0f, 90L);
            // Pre-capture clean dock backdrop BEFORE lens overlay becomes visible (0ms lag, 0 feedback loop!)
            FloatingLensOverlayView overlay = ensureLensOverlay();
            if (overlay != null && overlay.getVisibility() != View.VISIBLE) {
                overlay.preCaptureStrip(this);
            }
            if (capsuleAnimating) return;
            float[] cur = computeTabSlotBounds(selectedVisualIndex);
            if (cur != null) {
                ensureSpringInitialized(cur);
                springTargetLeft = cur[0] - cur[1] * 0.5f;
                springTargetRight = cur[0] + cur[1] * 0.5f;
                animatedCapsuleCenterX = cur[0];
                animatedCapsuleWidth = cur[1];
            }
        }

        void onTouchLightMove(float localX, float localY) {
            touchLocalX = localX;
            touchLocalY = localY;
            if (touchGlow > 0.05f) {
                selfAnimationFrame = true;
                postInvalidateOnAnimation();
            }
        }

        void onTouchPressUp() {
            animateTouchGlowTo(0f, 260L);
            if (isDraggingCapsule || capsuleAnimating) return;
            springHoldOpen = false;
            springLiftTarget = 0f;
            if (capsuleLift > 0.01f) {
                startSpringDriverIfNeeded();
            }
        }

        private void animateTouchGlowTo(float target, long durationMs) {
            if (touchGlowAnimator != null) touchGlowAnimator.cancel();
            float start = touchGlow;
            if (Math.abs(target - start) < 0.01f) {
                touchGlow = target;
                invalidate();
                return;
            }
            touchGlowAnimator = ValueAnimator.ofFloat(start, target);
            touchGlowAnimator.setDuration(durationMs);
            touchGlowAnimator.setInterpolator(new DecelerateInterpolator());
            touchGlowAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator anim) {
                    touchGlow = (Float) anim.getAnimatedValue();
                    selfAnimationFrame = true;
                    if (capsuleLift > 0.01f) syncLensOverlay();
                    postInvalidateOnAnimation();
                }
            });
            touchGlowAnimator.start();
        }

        private void startFormationReveal() {
            if (!isLiquidGlassEnabledCached()) {
                formationProgress = 1f;
                return;
            }
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            if (cfg.styleId != LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS) {
                formationProgress = 1f;
                return;
            }
            if (formationAnimator != null) formationAnimator.cancel();
            formationProgress = 0.05f;
            formationAnimator = ValueAnimator.ofFloat(0.05f, 1f);
            formationAnimator.setDuration(420L);
            formationAnimator.setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f));
            formationAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator anim) {
                    formationProgress = (Float) anim.getAnimatedValue();
                    backdropDirty = true;
                    postInvalidateOnAnimation();
                }
            });
            formationAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    formationProgress = 1f;
                    backdropDirty = true;
                    invalidate();
                }
            });
            formationAnimator.start();
        }

        private void syncTiltSensor() {
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            boolean want = isLiquidGlassEnabledCached()
                    && cfg.styleId == LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS
                    && cfg.reflection > 8
                    && isAttachedToWindow()
                    && getVisibility() == View.VISIBLE
                    && getWindowVisibility() == View.VISIBLE;
            if (want && !tiltRegistered) {
                try {
                    if (sensorManager == null) {
                        sensorManager = (SensorManager) getContext().getApplicationContext().getSystemService(Context.SENSOR_SERVICE);
                    }
                    if (sensorManager != null) {
                        if (tiltSensor == null) {
                            tiltSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
                            if (tiltSensor == null) {
                                tiltSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                            }
                        }
                        if (tiltSensor != null) {
                            tiltRegistered = sensorManager.registerListener(tiltListener, tiltSensor, SensorManager.SENSOR_DELAY_UI);
                        }
                    }
                } catch (Throwable ignored) {
                    tiltRegistered = false;
                }
            } else if (!want && tiltRegistered) {
                try {
                    if (sensorManager != null) {
                        sensorManager.unregisterListener(tiltListener);
                    }
                } catch (Throwable ignored) {}
                tiltRegistered = false;
            }
        }

        private void applyAdaptiveSamples(float rawLuma, float rawBusy) {
            float l = Math.max(0f, Math.min(1f, rawLuma));
            float b = Math.max(0f, Math.min(1f, rawBusy));
            adaptiveLuma += (l - adaptiveLuma) * 0.28f;
            adaptiveBusy += (b - adaptiveBusy) * 0.30f;
            sCurrentAdaptiveLuma = adaptiveLuma;
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            boolean wantLight = (cfg.styleId == LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS && cfg.opacity < 48)
                    && (adaptiveIsLight ? adaptiveLuma >= 0.52f : adaptiveLuma >= 0.68f);
            if (wantLight != adaptiveIsLight) {
                adaptiveIsLight = wantLight;
                if (hostsViewTabs && boundBottomBar != null) {
                    styleVisibleTabs(boundBottomBar, selectedVisualIndex, false);
                }
                invalidate();
            }
        }

        private void requestAboveBarAdaptiveProbeIfNeeded() {
            if (stripSamplePending || Build.VERSION.SDK_INT < 26 || Api29RenderHelper.isEmulatorOrLowEnd()) return;
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            if (!isLiquidGlassEnabledCached() || cfg.styleId != LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS) return;
            long now = SystemClock.uptimeMillis();
            if (now - lastStripSampleMs < 480L) return;
            Activity act = findActivityFromContext(getContext());
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            Window win = act.getWindow();
            if (win == null || win.getDecorView() == null) return;
            int decorW = win.getDecorView().getWidth();
            int decorH = win.getDecorView().getHeight();
            if (decorW <= 16 || decorH <= 32 || getHeight() <= 0) return;

            getLocationInWindow(adaptDockLoc);
            int gap = dp(getContext(), 3);
            int stripH = dp(getContext(), 12);
            int bottom = adaptDockLoc[1] - gap;
            int top = bottom - stripH;
            if (top < 0 || bottom <= top) return;
            int left = Math.max(0, adaptDockLoc[0] + dp(getContext(), 12));
            int right = Math.min(decorW, adaptDockLoc[0] + getWidth() - dp(getContext(), 12));
            if (right - left < 16) return;

            // Sample strictly ABOVE the dock so there is zero feedback loop and zero RenderNode cycle.
            lastStripSampleMs = now;
            try {
                if (adaptStripBitmap == null || adaptStripBitmap.getWidth() != 16 || adaptStripBitmap.getHeight() != 4) {
                    if (adaptStripBitmap != null) adaptStripBitmap.recycle();
                    adaptStripBitmap = Bitmap.createBitmap(16, 4, Bitmap.Config.ARGB_8888);
                }
                final Bitmap reqBmp = adaptStripBitmap;
                adaptStripRect.set(left, top, right, bottom);
                stripSamplePending = true;
                android.view.PixelCopy.request(win, adaptStripRect, reqBmp, new android.view.PixelCopy.OnPixelCopyFinishedListener() {
                    @Override
                    public void onPixelCopyFinished(int copyResult) {
                        stripSamplePending = false;
                        try {
                            if (copyResult == android.view.PixelCopy.SUCCESS
                                    && reqBmp != null && reqBmp == adaptStripBitmap && !reqBmp.isRecycled()) {
                                reqBmp.getPixels(adaptStripPixels, 0, 16, 0, 0, 16, 4);
                                float sumL = 0f;
                                float sumDelta = 0f;
                                int deltaN = 0;
                                for (int y = 0; y < 4; y++) {
                                    float prev = -1f;
                                    for (int x = 0; x < 16; x++) {
                                        int px = adaptStripPixels[y * 16 + x];
                                        float r = ((px >>> 16) & 0xFF) / 255f;
                                        float g = ((px >>> 8) & 0xFF) / 255f;
                                        float b = (px & 0xFF) / 255f;
                                        float lum = 0.299f * r + 0.587f * g + 0.114f * b;
                                        sumL += lum;
                                        if (prev >= 0f) {
                                            sumDelta += Math.abs(lum - prev);
                                            deltaN++;
                                        }
                                        prev = lum;
                                    }
                                }
                                float avgL = sumL / 64f;
                                float busy = deltaN > 0 ? Math.min(1f, (sumDelta / deltaN) * 3.8f) : 0f;
                                applyAdaptiveSamples(avgL, busy);
                            }
                        } catch (Throwable ignored) {}
                    }
                }, MAIN_HANDLER);
            } catch (Throwable ignored) {
                stripSamplePending = false;
            }
        }

        void onDragStart(float localX) {
            if (capsuleAnimator != null) capsuleAnimator.cancel();
            if (liftAnimator != null) liftAnimator.cancel();
            isDraggingCapsule = true;
            springHoldOpen = true;
            settlingTargetTab = -1;
            dragHoveredTab = selectedVisualIndex;
            float[] cur = computeTabSlotBounds(selectedVisualIndex);
            if (cur != null) {
                ensureSpringInitialized(cur);
                springTargetLeft = cur[0] - cur[1] * 0.5f;
                springTargetRight = cur[0] + cur[1] * 0.5f;
                animatedCapsuleCenterX = cur[0];
                animatedCapsuleWidth = cur[1];
            }
            FloatingLensOverlayView overlay = ensureLensOverlay();
            if (overlay != null && overlay.getVisibility() != View.VISIBLE) {
                overlay.preCaptureStrip(this);
            }
            springLiftTarget = 1.0f;
            capsuleAnimating = true;
            startSpringDriverIfNeeded();
            syncLensOverlay();
            postInvalidateOnAnimation();
        }

        void onDragMove(float localX, float velocityX) {
            if (!isDraggingCapsule) return;
            int count = getCurrentTabCount();
            float[] first = computeTabSlotBounds(0);
            float[] last = computeTabSlotBounds(count - 1);
            if (first == null || last == null) return;

            float maxOver = dpf(getContext(), 12f);
            float targetCx = applyRubberBand(localX, first[0], last[0], maxOver);
            int hovered = findNearestTabIndex(targetCx);
            float[] hb = computeTabSlotBounds(hovered);
            float targetW = (hb != null) ? hb[1] : first[1];
            springTargetLeft = targetCx - targetW * 0.5f;
            springTargetRight = targetCx + targetW * 0.5f;
            springLiftTarget = 1.0f;
            startSpringDriverIfNeeded();

            if (hovered != dragHoveredTab) {
                dragHoveredTab = hovered;
                try {
                    performHapticFeedback(Build.VERSION.SDK_INT >= 27
                            ? HapticFeedbackConstants.CLOCK_TICK
                            : HapticFeedbackConstants.KEYBOARD_TAP);
                } catch (Throwable ignored) {}
            }
        }

        int computeTargetTabOnRelease(float localX, float velocityX) {
            int count = getCurrentTabCount();
            float cx = (springRight > springLeft) ? ((springLeft + springRight) * 0.5f)
                    : ((animatedCapsuleCenterX > 0f) ? animatedCapsuleCenterX : localX);
            int nearest = findNearestTabIndex(cx);
            float flingThreshold = dpf(getContext(), 420f);
            if (Math.abs(velocityX) > flingThreshold) {
                if (velocityX > 0f && nearest < count - 1) {
                    return nearest + 1;
                } else if (velocityX < 0f && nearest > 0) {
                    return nearest - 1;
                }
            }
            return Math.max(0, Math.min(count - 1, nearest));
        }

        void onDragEnd(int targetTab) {
            isDraggingCapsule = false;
            springHoldOpen = false;
            dragHoveredTab = -1;
            animateTouchGlowTo(0f, 260L);
            selectedVisualIndex = targetTab;
            if (hostsViewTabs) {
                sLastSelectedVisualIndex = targetTab;
            } else {
                sComposeLastSelectedIndex = targetTab;
            }
            float[] toBounds = computeTabSlotBounds(targetTab);
            if (toBounds == null) {
                stopSpringDriver();
                capsuleLift = 0f;
                springLiftTarget = 0f;
                capsuleStretchX = 0f;
                capsuleGlowBoost = 0f;
                hideLensOverlay();
                postInvalidateOnAnimation();
                return;
            }

            if (capsuleAnimator != null) capsuleAnimator.cancel();
            if (liftAnimator != null) liftAnimator.cancel();

            ensureSpringInitialized(toBounds);
            springTargetLeft = toBounds[0] - toBounds[1] * 0.5f;
            springTargetRight = toBounds[0] + toBounds[1] * 0.5f;
            springLiftTarget = 0f;
            settlingTargetTab = targetTab;
            capsuleAnimating = true;
            startSpringDriverIfNeeded();
        }

        private FloatingLensOverlayView ensureLensOverlay() {
            FloatingLensOverlayView existing = lensOverlayRef != null ? lensOverlayRef.get() : null;
            if (existing != null && existing.getParent() != null) {
                return existing;
            }
            Activity act = findActivityFromContext(getContext());
            if (act == null) return null;
            View content = act.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return null;
            FrameLayout root = (FrameLayout) content;
            FloatingLensOverlayView overlay = new FloatingLensOverlayView(getContext());
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            overlay.setVisibility(View.GONE);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            root.addView(overlay, lp);
            lensOverlayRef = new WeakReference<FloatingLensOverlayView>(overlay);
            return overlay;
        }

        private void computeLiveCapsuleRect(RectF outRect, int w, int h) {
            if (springLeft < 0f || springRight <= springLeft) {
                float[] bounds = computeTabSlotBounds(selectedVisualIndex);
                if (bounds == null) return;
                ensureSpringInitialized(bounds);
                animatedCapsuleCenterX = bounds[0];
                animatedCapsuleWidth = bounds[1];
            }
            float lift = Math.max(0f, Math.min(1.04f, capsuleLift));
            float restVPad = dpf(getContext(), 4.5f);
            // Sleek horizontal stadium capsule (matches video_20261230_095710.mp4 — hugs dock rim, NOT spherical!)
            float expandY = dpf(getContext(), 2.5f) * lift;
            float top = restVPad - expandY;
            float bottom = h - restVPad + expandY;
            float pillH = Math.max(dpf(getContext(), 34f), bottom - top);

            float padX = dpf(getContext(), 13.5f) * lift;
            float left = springLeft - padX;
            float right = springRight + padX;
            float minPillW = (lift > 0.05f) ? (pillH * (1.18f + 0.48f * Math.min(1f, lift))) : (springRight - springLeft);
            if (right - left < minPillW) {
                float mid = (left + right) * 0.5f;
                left = mid - minPillW * 0.5f;
                right = mid + minPillW * 0.5f;
            }
            if (lift < 0.02f && !isDraggingCapsule) {
                left = Math.max(dpf(getContext(), 5f), left);
                right = Math.min(w - dpf(getContext(), 5f), right);
            }
            outRect.set(left, top, right, bottom);
        }

        private void syncLensOverlay() {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            if (capsuleLift <= 0.01f && !isDraggingCapsule && !capsuleAnimating) {
                hideLensOverlay();
                return;
            }
            FloatingLensOverlayView overlay = ensureLensOverlay();
            if (overlay == null) return;
            computeLiveCapsuleRect(liveLensRect, w, h);
            getLocationInWindow(tmpDockLoc);
            overlay.getLocationInWindow(tmpOverlayLoc);
            float ox = tmpDockLoc[0] - tmpOverlayLoc[0];
            float oy = tmpDockLoc[1] - tmpOverlayLoc[1];
            overlay.updateLens(
                    liveLensRect.left + ox,
                    liveLensRect.top + oy,
                    liveLensRect.right + ox,
                    liveLensRect.bottom + oy,
                    capsuleLift,
                    capsuleGlowBoost,
                    tiltX,
                    tiltY,
                    (touchLocalX >= 0f ? touchLocalX + ox : (liveLensRect.centerX() + ox)),
                    (touchLocalY >= 0f ? touchLocalY + oy : (liveLensRect.centerY() + oy)),
                    touchGlow
            );
            if (overlay.getVisibility() != View.VISIBLE) {
                overlay.requestStripCaptureIfNeeded(this);
                overlay.setVisibility(View.VISIBLE);
                overlay.bringToFront();
            }
            overlay.invalidate();
        }

        private void hideLensOverlay() {
            FloatingLensOverlayView overlay = lensOverlayRef != null ? lensOverlayRef.get() : null;
            if (overlay != null) {
                overlay.setVisibility(View.GONE);
                overlay.markStripStale();
            }
        }

        public void scheduleSettleCaptures() {
            MAIN_HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    backdropDirty = true;
                    invalidate();
                }
            }, 90L);
            MAIN_HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    backdropDirty = true;
                    invalidate();
                }
            }, 280L);
            MAIN_HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    backdropDirty = true;
                    invalidate();
                }
            }, 650L);
        }

        private void syncAmbientAnimator() {
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            boolean wantAnim = isLiquidGlassEnabledCached()
                    && cfg.hasAnimatedEffect()
                    && isAttachedToWindow()
                    && getVisibility() == View.VISIBLE
                    && getWindowVisibility() == View.VISIBLE;
            if (wantAnim) {
                if (ambientAnimator == null) {
                    ambientAnimator = ValueAnimator.ofFloat(0f, 1f);
                    ambientAnimator.setDuration(4200L);
                    ambientAnimator.setRepeatCount(ValueAnimator.INFINITE);
                    ambientAnimator.setInterpolator(new android.view.animation.LinearInterpolator());
                    ambientAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                        @Override
                        public void onAnimationUpdate(ValueAnimator animation) {
                            ambientPhase = (Float) animation.getAnimatedValue();
                            selfAnimationFrame = true;
                            postInvalidateOnAnimation();
                        }
                    });
                    ambientAnimator.start();
                } else if (!ambientAnimator.isRunning()) {
                    ambientAnimator.start();
                }
            } else if (ambientAnimator != null) {
                ambientAnimator.cancel();
                ambientAnimator = null;
            }
        }

        public void refreshGlassAppearance() {
            styleRenderer.invalidateCache();
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            int w = getWidth();
            int h = getHeight();
            if (w > 0 && h > 0) {
                float r = cfg.resolveCornerPx(getContext(), h);
                pillRect.set(0f, 0f, w, h);
                pillClipPath.reset();
                pillClipPath.addRoundRect(pillRect, r, r, Path.Direction.CW);
                setElevation(isLiquidGlassEnabledCached() ? dpf(getContext(), 4f + 12f * (cfg.shadow / 100f)) : 0f);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    setClipToOutline(false);
                    invalidateOutline();
                }
            }
            int vHash = cfg.visualHash();
            if (vHash != lastAppliedConfigHash || cfg.blur != lastAppliedBlurVal || cfg.cornerRadius != lastAppliedCornerVal) {
                lastAppliedConfigHash = vHash;
                lastAppliedBlurVal = cfg.blur;
                lastAppliedCornerVal = cfg.cornerRadius;
                gpuBackdropRecorded = false;
                backdropDirty = true;
                if (backdropSource != null && w > 0 && h > 0 && !sIsCapturingBackdrop) {
                    captureBackdropNow();
                }
            }
            if (hostsViewTabs && boundBottomBar != null) {
                styleVisibleTabs(boundBottomBar, selectedVisualIndex, false);
            }
            if (cfg.styleId != lastFormationStyleId) {
                lastFormationStyleId = cfg.styleId;
                if (isAttachedToWindow() && getWidth() > 0) {
                    startFormationReveal();
                }
            }
            syncAmbientAnimator();
            syncTiltSensor();
            invalidate();
            postInvalidateOnAnimation();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            registerLiveDock(this);
            attachListeners();
            installSwipeWindowCallback(findActivityFromContext(getContext()), this);
            LiquidGlassNavBarStyle.loadConfig(getContext());
            refreshGlassAppearance();
            startFormationReveal();
            scheduleSettleCaptures();
            syncAmbientAnimator();
            syncTiltSensor();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == View.VISIBLE) {
                registerLiveDock(this);
                LiquidGlassNavBarStyle.loadConfig(getContext());
                refreshGlassAppearance();
            }
            syncAmbientAnimator();
            syncTiltSensor();
        }

        @Override
        protected void onDetachedFromWindow() {
            unregisterLiveDock(this);
            detachListeners();
            if (tiltRegistered && sensorManager != null) {
                try {
                    sensorManager.unregisterListener(tiltListener);
                } catch (Throwable ignored) {}
                tiltRegistered = false;
            }
            if (probeBitmap != null) {
                probeBitmap.recycle();
                probeBitmap = null;
                probeCanvas = null;
            }
            if (adaptStripBitmap != null) {
                adaptStripBitmap.recycle();
                adaptStripBitmap = null;
            }
            stripSamplePending = false;
            if (ambientAnimator != null) {
                ambientAnimator.cancel();
                ambientAnimator = null;
            }
            if (formationAnimator != null) {
                formationAnimator.cancel();
                formationAnimator = null;
            }
            if (touchGlowAnimator != null) {
                touchGlowAnimator.cancel();
                touchGlowAnimator = null;
            }
            stopSpringDriver();
            if (capsuleAnimator != null) {
                capsuleAnimator.cancel();
            }
            if (liftAnimator != null) {
                liftAnimator.cancel();
            }
            FloatingLensOverlayView overlay = lensOverlayRef != null ? lensOverlayRef.get() : null;
            if (overlay != null && overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
            lensOverlayRef = null;
            super.onDetachedFromWindow();
        }

        private void attachListeners() {
            View target = backdropSource != null ? backdropSource : this;
            ViewTreeObserver vto = target.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                observedVto = vto;
                vto.addOnPreDrawListener(preDrawListener);
                vto.addOnScrollChangedListener(scrollChangedListener);
                vto.addOnGlobalLayoutListener(globalLayoutListener);
            }
        }

        private void detachListeners() {
            if (observedVto != null && observedVto.isAlive()) {
                observedVto.removeOnPreDrawListener(preDrawListener);
                observedVto.removeOnScrollChangedListener(scrollChangedListener);
                observedVto.removeOnGlobalLayoutListener(globalLayoutListener);
            }
            observedVto = null;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            updateShadingGradients(w, h);
            backdropDirty = true;
            if (w > 0 && h > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                // Keep outline for elevation shadow, but NEVER clipToOutline or the canvas drop shadow gets chopped off.
                setClipToOutline(false);
                setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, android.graphics.Outline outline) {
                        LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(view.getContext());
                        float r = cfg.resolveCornerPx(view.getContext(), view.getHeight());
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r);
                    }
                });
            }
            if (w != oldw || h != oldh) {
                animatedCapsuleCenterX = -1f;
            }
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            super.onLayout(changed, left, top, right, bottom);
            if (changed) {
                animatedCapsuleCenterX = -1f;
            }
        }

        private void updateShadingGradients(int w, int h) {
            if (w <= 0 || h <= 0) return;
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            float r = cfg.resolveCornerPx(getContext(), h);
            pillRect.set(0f, 0f, w, h);
            pillClipPath.reset();
            pillClipPath.addRoundRect(pillRect, r, r, Path.Direction.CW);

            float inset = dpf(getContext(), 1.2f);
            innerBorderRect.set(inset, inset, w - inset, h - inset);
            styleRenderer.invalidateCache();
        }

        private void onBackdropPreDraw() {
            if (sIsCapturingBackdrop) return;
            if (!hostsViewTabs && backdropSource != null && !overlapsInWindow(backdropSource, this)) {
                detachListeners();
                backdropSource = null;
                gpuBackdropRecorded = false;
                if (blurBitmap != null) {
                    blurBitmap.eraseColor(Color.TRANSPARENT);
                }
                backdropDirty = true;
                attachListeners();
            }
            if (!hostsViewTabs && backdropSource == null) {
                ensureComposeFullScreenBackdrop(this);
                if (backdropSource == null) {
                    View resolved = findComposeBackdropSource(this);
                    if (resolved != null) {
                        attachBackdropSource(resolved);
                    }
                }
            }
            if (backdropSource == null || getWidth() <= 0 || getHeight() <= 0) return;
            // Prioritize 60-120fps capsule glide frames without synchronous backdrop re-captures
            if (capsuleAnimating && !backdropDirty) return;

            long now = System.currentTimeMillis();
            boolean shouldCapture = backdropDirty || (!selfAnimationFrame && (now - lastCaptureMs >= 32L));
            selfAnimationFrame = false;

            if (!shouldCapture) return;
            backdropDirty = false;
            lastCaptureMs = now;
            captureBackdropNow();
        }

        private boolean checkBackdropOpaqueBlack(View source, float relX, float relY, int w, int h) {
            if (hostsViewTabs || source == null || w <= 0 || h <= 0) return false;
            long now = SystemClock.uptimeMillis();
            if (source == lastBlackProbeSrc && (now - lastBlackProbeMs) < 350L) {
                return backdropSuppressDraw;
            }
            lastBlackProbeSrc = source;
            lastBlackProbeMs = now;
            try {
                if (probeBitmap == null) {
                    probeBitmap = Bitmap.createBitmap(16, 4, Bitmap.Config.ARGB_8888);
                    probeCanvas = new Canvas(probeBitmap);
                }
                probeBitmap.eraseColor(Color.TRANSPARENT);
                int save = probeCanvas.save();
                probeCanvas.scale(16f / (float) w, 4f / (float) h);
                probeCanvas.translate(-relX, -relY);
                source.draw(probeCanvas);
                probeCanvas.restoreToCount(save);
                probeBitmap.getPixels(probePixels, 0, 16, 0, 0, 16, 4);
                int opaque = 0;
                int nonBlack = 0;
                float sumL = 0f;
                float sumDelta = 0f;
                int deltaN = 0;
                for (int y = 0; y < 4; y++) {
                    float prev = -1f;
                    for (int x = 0; x < 16; x++) {
                        int px = probePixels[y * 16 + x];
                        int a = (px >>> 24) & 0xFF;
                        int ri = (px >>> 16) & 0xFF;
                        int gi = (px >>> 8) & 0xFF;
                        int bi = px & 0xFF;
                        if (a >= 200) {
                            opaque++;
                            if (ri > 12 || gi > 12 || bi > 12) {
                                nonBlack++;
                            }
                        }
                        float lum = (0.299f * ri + 0.587f * gi + 0.114f * bi) / 255f;
                        sumL += lum;
                        if (prev >= 0f) {
                            sumDelta += Math.abs(lum - prev);
                            deltaN++;
                        }
                        prev = lum;
                    }
                }
                boolean isOpaqueBlack = (opaque >= 48 && nonBlack == 0);
                if (!isOpaqueBlack && opaque >= 16) {
                    float avgL = sumL / 64f;
                    float busy = deltaN > 0 ? Math.min(1f, (sumDelta / deltaN) * 3.8f) : 0f;
                    applyAdaptiveSamples(avgL, busy);
                }
                // Suppress when sampled backing is solid opaque black (hides live Compose content behind pill)
                return isOpaqueBlack;
            } catch (Throwable ignored) {
                return false;
            }
        }

        private void captureBackdropNow() {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            boolean lensing = isLensingStyle(cfg.styleId);
            // Allow capture even at blur == 0 for true optical Liquid Glass lensing ("doesn't smear, bends like a lens!")
            if (!lensing && cfg.blur <= 1) {
                gpuBackdropRecorded = false;
                backdropSuppressDraw = true;
                return;
            }

            // HARD SAFETY INVARIANT: NEVER record an ancestor of `this` (e.g. android.R.id.content or
            // AndroidComposeView) into a RenderNode — doing so creates a native HWUI RenderNode DAG cycle
            // and crashes RenderThread in computeTransformImpl(). Only capture strictly non-ancestor views.
            if (backdropSource == null || isSelfOrAncestor(backdropSource, this)) {
                gpuBackdropRecorded = false;
                backdropSuppressDraw = true;
                requestAboveBarAdaptiveProbeIfNeeded();
                return;
            }
            if (backdropSource.getWidth() <= 0 || backdropSource.getHeight() <= 0
                    || backdropSource.getAlpha() < 0.05f) {
                gpuBackdropRecorded = false;
                backdropSuppressDraw = true;
                requestAboveBarAdaptiveProbeIfNeeded();
                return;
            }

            int[] myLoc = new int[2];
            int[] srcLoc = new int[2];
            getLocationInWindow(myLoc);
            backdropSource.getLocationInWindow(srcLoc);
            float relX = myLoc[0] - srcLoc[0];
            float relY = myLoc[1] - srcLoc[1];

            sIsCapturingBackdrop = true;
            try {
                backdropSuppressDraw = checkBackdropOpaqueBlack(backdropSource, relX, relY, w, h);
                if (backdropSuppressDraw) {
                    gpuBackdropRecorded = false;
                    requestAboveBarAdaptiveProbeIfNeeded();
                    return;
                }
                boolean useGpu = Build.VERSION.SDK_INT >= 31
                        && isHardwareAccelerated()
                        && !Api29RenderHelper.isEmulatorOrLowEnd();
                if (useGpu) {
                    captureGpuRenderNode(w, h, relX, relY);
                } else {
                    captureSoftwareStackBlur(w, h, relX, relY);
                }
            } catch (Throwable t) {
                // Safe fallback to software blur if hardware capture unavailable
                try {
                    captureSoftwareStackBlur(w, h, relX, relY);
                } catch (Throwable ignored) {}
            } finally {
                sIsCapturingBackdrop = false;
            }
        }

        private void captureGpuRenderNode(int w, int h, float relX, float relY) {
            if (backdropSource == null || isSelfOrAncestor(backdropSource, this)) {
                gpuBackdropRecorded = false;
                return;
            }
            int nodeW = w + bleedPx * 2;
            int nodeH = h + bleedPx * 2;
            if (gpuBackdropNode == null) {
                gpuBackdropNode = Api29RenderHelper.createNode("LiquidGlassDockBackdrop");
            }
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            int vHash = cfg.visualHash();
            // Quantize dynamic uniforms so tilt/touch/formation update smoothly without churning shaders
            int dynSig = (Math.round(tiltX * 16f) & 0xFF)
                    ^ ((Math.round(tiltY * 16f) & 0xFF) << 6)
                    ^ ((Math.round(formationProgress * 20f) & 0x3F) << 12)
                    ^ ((Math.round(touchGlow * 16f) & 0x1F) << 18)
                    ^ ((Math.round(touchLocalX / 12f) & 0x3F) << 23)
                    ^ ((Math.round(adaptiveLuma * 12f) & 0xF) << 1)
                    ^ ((Math.round(adaptiveBusy * 12f) & 0xF) << 28);
            if (recordedW != nodeW || recordedH != nodeH || !gpuBackdropRecorded
                    || lastAppliedConfigHash != vHash || lastDynamicShaderSig != dynSig) {
                recordedW = nodeW;
                recordedH = nodeH;
                lastAppliedConfigHash = vHash;
                lastDynamicShaderSig = dynSig;
                float dynBlur = cfg.resolveBlurRadiusPx(getContext());
                float dynCorner = cfg.resolveCornerPx(getContext(), h);
                float dynRefract = (cfg.styleId == LiquidGlassNavBarStyle.STYLE_CLEAR_WATERDROP)
                        ? dpf(getContext(), 14f * (0.4f + 0.8f * (cfg.depth / 100f)))
                        : (cfg.styleId == LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS
                                ? dpf(getContext(), 13.5f * (0.4f + 0.85f * (cfg.depth / 100f)))
                                : dpf(getContext(), 3.5f * (0.3f + 0.7f * (cfg.depth / 100f))));
                float dynDisp = (cfg.styleId == LiquidGlassNavBarStyle.STYLE_IRIDESCENT_PRISM)
                        ? dpf(getContext(), 3.6f)
                        : (cfg.styleId == LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS
                                ? dpf(getContext(), 2.2f)
                                : dpf(getContext(), 0.35f));
                float tintStrength = (cfg.styleId == LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS)
                        ? 0.14f * (Math.max(0, Math.min(100, cfg.opacity)) / 100f)
                        : 0.0f;
                float fresnelStrength = Math.max(0, Math.min(100, cfg.reflection)) / 100f;
                Api29RenderHelper.configureEffect(
                        gpuBackdropNode,
                        nodeW,
                        nodeH,
                        w,
                        h,
                        dynCorner,
                        bleedPx,
                        dynBlur,
                        dpf(getContext(), 16f),
                        dynRefract,
                        dynDisp,
                        tintStrength,
                        fresnelStrength,
                        tiltX,
                        tiltY,
                        touchLocalX,
                        (touchLocalY >= 0f ? touchLocalY : h * 0.5f),
                        touchGlow,
                        adaptiveLuma,
                        adaptiveBusy,
                        formationProgress
                );
            }
            gpuBackdropRecorded = Api29RenderHelper.recordBackdrop(
                    gpuBackdropNode,
                    backdropSource,
                    nodeW,
                    nodeH,
                    -relX + bleedPx,
                    -relY + bleedPx
            );
        }

        private void captureSoftwareStackBlur(int w, int h, float relX, float relY) {
            final float scale = 0.25f;
            int bw = Math.max(8, Math.round((w + bleedPx * 2) * scale));
            int bh = Math.max(8, Math.round((h + bleedPx * 2) * scale));
            if (blurBitmap == null || blurBitmap.getWidth() != bw || blurBitmap.getHeight() != bh) {
                if (blurBitmap != null) blurBitmap.recycle();
                blurBitmap = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
                blurCanvas = new Canvas(blurBitmap);
                blurShader = new BitmapShader(blurBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                refractEdgeShader = new BitmapShader(blurBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                blurBitmapPaint.setShader(blurShader);
                refractRimPaint.setShader(refractEdgeShader);
                refractRimPaint.setStyle(Paint.Style.STROKE);
                refractRimPaint.setStrokeWidth(dpf(getContext(), 7f));
            }
            blurBitmap.eraseColor(Color.TRANSPARENT);
            int save = blurCanvas.save();
            blurCanvas.scale(scale, scale);
            blurCanvas.translate(-relX + bleedPx, -relY + bleedPx);
            backdropSource.draw(blurCanvas);
            blurCanvas.restoreToCount(save);

            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            int stackR = cfg.resolveStackBlurRadius();
            if (stackR > 0) {
                fastStackBlur(blurBitmap, stackR);
            }

            shaderMatrix.reset();
            shaderMatrix.setScale(1f / scale, 1f / scale);
            shaderMatrix.postTranslate(-bleedPx, -bleedPx);
            blurShader.setLocalMatrix(shaderMatrix);

            // Curved edge magnification refraction rim (~1.10x from dock center scaled by formation)
            float mag = 1.0f + 0.10f * formationProgress;
            refractMatrix.reset();
            refractMatrix.setScale(mag / scale, mag / scale);
            refractMatrix.postTranslate(-bleedPx - w * ((mag - 1f) * 0.5f), -bleedPx - h * ((mag - 1f) * 0.5f));
            refractEdgeShader.setLocalMatrix(refractMatrix);
        }

        private float[] computeTabSlotBounds(int visualIndex) {
            int w = getWidth();
            if (w <= 0) return null;

            if (hostsViewTabs && boundBottomBar != null) {
                List<View> tabs = collectVisibleTabItems(boundBottomBar);
                if (visualIndex >= 0 && visualIndex < tabs.size()) {
                    View tab = tabs.get(visualIndex);
                    if (tab.getWidth() > 0) {
                        int left = tab.getLeft();
                        ViewParent p = tab.getParent();
                        while (p instanceof View && p != this) {
                            left += ((View) p).getLeft();
                            p = p.getParent();
                        }
                        float tabW = tab.getWidth();
                        float padX = dpf(getContext(), 4f);
                        float capW = Math.max(dpf(getContext(), 48f), tabW - padX * 2f);
                        return new float[] { left + tabW * 0.5f, capW };
                    }
                }
                int count = Math.max(1, tabs.size());
                float hPad = dpf(getContext(), 6f);
                float slotW = (w - hPad * 2f) / count;
                float clampedIdx = Math.max(0, Math.min(visualIndex, count - 1));
                float cx = hPad + (clampedIdx + 0.5f) * slotW;
                return new float[] { cx, Math.max(dpf(getContext(), 48f), slotW - dpf(getContext(), 8f)) };
            }

            // Compose tab slot calculation: matches equal-weight Row slots edge-to-edge inside pill
            int count = Math.max(1, composeTabCount);
            float slotW = (float) w / (float) count;
            float clampedIdx = Math.max(0, Math.min(visualIndex, count - 1));
            float cx = (clampedIdx + 0.5f) * slotW;
            return new float[] { cx, Math.max(dpf(getContext(), 44f), slotW - dpf(getContext(), 6f)) };
        }

        public void applyLiquidGlassMode(boolean enabled) {
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            setElevation(enabled ? dpf(getContext(), 4f + 12f * (cfg.shadow / 100f)) : 0f);
            if (hostsViewTabs && boundBottomBar != null) {
                requestApplyInsets();
                styleVisibleTabs(boundBottomBar, selectedVisualIndex, false);
            }
            if (enabled) {
                backdropDirty = true;
            }
            invalidate();
        }

        @Override
        public void draw(Canvas canvas) {
            if (sIsCapturingBackdrop) return;
            super.draw(canvas);
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            // Suppress self while recording backdrop to avoid recursion
            if (sIsCapturingBackdrop) return;

            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                super.dispatchDraw(canvas);
                return;
            }

            if (!isLiquidGlassEnabledCached()) {
                // Classic Crunchyroll solid dark bottom navigation bar when toggled OFF
                Paint classicPaint = new Paint();
                classicPaint.setColor(0xFF18191F);
                canvas.drawRect(0f, 0f, w, h, classicPaint);
                classicPaint.setColor(0x22FFFFFF);
                canvas.drawRect(0f, 0f, w, dpf(getContext(), 0.75f), classicPaint);
                super.dispatchDraw(canvas);
                return;
            }

            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            float r = cfg.resolveCornerPx(getContext(), h);
            pillRect.set(0f, 0f, w, h);
            pillClipPath.reset();
            pillClipPath.addRoundRect(pillRect, r, r, Path.Direction.CW);

            // 1. Adaptive floating ambient drop shadow (deepens over text/busy content, softens over white pages)
            styleRenderer.drawShadow(canvas, getContext(), w, h, cfg, adaptiveBusy, adaptiveLuma, formationProgress);

            // 2. Clipped Glass surface (optical lensing + optional blur + active style layers + tilt lights + touch glow)
            int glassSave = canvas.save();
            canvas.clipPath(pillClipPath);

            boolean drewGpu = false;
            boolean allowBackdrop = !backdropSuppressDraw && (cfg.blur > 0 || isLensingStyle(cfg.styleId));
            if (allowBackdrop && Build.VERSION.SDK_INT >= 31 && !Api29RenderHelper.isEmulatorOrLowEnd()
                    && canvas.isHardwareAccelerated() && gpuBackdropNode != null && gpuBackdropRecorded) {
                int nodeSave = canvas.save();
                canvas.translate(-bleedPx, -bleedPx);
                drewGpu = Api29RenderHelper.drawNode(canvas, gpuBackdropNode);
                canvas.restoreToCount(nodeSave);
            }

            if (allowBackdrop && !drewGpu && blurBitmap != null && blurShader != null) {
                canvas.drawRoundRect(pillRect, r, r, blurBitmapPaint);
                if (refractEdgeShader != null && (cfg.styleId == LiquidGlassNavBarStyle.STYLE_LIQUID_GLASS
                        || cfg.styleId == LiquidGlassNavBarStyle.STYLE_CLEAR_WATERDROP
                        || cfg.styleId == LiquidGlassNavBarStyle.STYLE_RIBBED_FLUTED)) {
                    canvas.drawRoundRect(innerBorderRect, Math.max(4f, r - dpf(getContext(), 1f)), Math.max(4f, r - dpf(getContext(), 1f)), refractRimPaint);
                }
            }

            if (backdropSuppressDraw || backdropSource == null) {
                requestAboveBarAdaptiveProbeIfNeeded();
            }

            String dockDiag = "id=" + cfg.styleId + "|op=" + cfg.opacity + "|blur=" + cfg.blur
                    + "|src=" + (backdropSource != null ? backdropSource.getClass().getSimpleName() : "null")
                    + "|suppress=" + backdropSuppressDraw + "|gpu=" + drewGpu
                    + "|luma=" + Math.round(adaptiveLuma * 100f) + "|busy=" + Math.round(adaptiveBusy * 100f);
            if (!dockDiag.equals(lastDockDiag)) {
                lastDockDiag = dockDiag;
                android.util.Log.i(TAG, "DockStyle: " + dockDiag);
            }

            // Active customizable style body, adaptive glaze, tilt speculars, touch illumination, frost/noise/prism/flutes
            styleRenderer.drawSurfaceLayers(
                    canvas, getContext(), w, h, cfg, ambientPhase,
                    tiltX, tiltY, touchLocalX, touchLocalY, touchGlow,
                    adaptiveLuma, adaptiveBusy, formationProgress
            );

            // 3. Separate floating Selected-Tab Glass Capsule inside the dock
            drawSelectedCapsule(canvas, w, h);

            // 4. Inner glass highlight lip (ramps smoothly with optical formation)
            styleRenderer.drawInnerLip(canvas, getContext(), w, h, cfg, formationProgress);

            canvas.restoreToCount(glassSave);

            // 5. Crisp outer rim border + tilt-reactive specular glint
            styleRenderer.drawOuterBorder(canvas, getContext(), w, h, cfg, tiltX, tiltY, formationProgress);

            // 6. Draw the tab icons, Account profile avatar, badges, and labels on top
            super.dispatchDraw(canvas);
        }

        private void drawSelectedCapsule(Canvas canvas, int w, int h) {
            if (!isDraggingCapsule && (animatedCapsuleCenterX < 0f || animatedCapsuleWidth <= 0f || capsuleAnimator == null || !capsuleAnimator.isRunning())) {
                float[] bounds = computeTabSlotBounds(selectedVisualIndex);
                if (bounds == null) return;
                animatedCapsuleCenterX = bounds[0];
                animatedCapsuleWidth = bounds[1];
            }

            // While lifted/dragging, FloatingLensOverlayView draws the full unclipped capsule across tabs;
            // smoothly fade the in-dock resting capsule out so there is zero double-pill ghosting.
            float liftFade = Math.max(0.0f, 1f - capsuleLift * 1.1f);
            if (liftFade <= 0.01f) return;
            computeLiveCapsuleRect(capsuleRect, w, h);
            // Clamp backing vertically inside dock glass clip
            float vPad = dpf(getContext(), 4.5f);
            float capLeft = Math.max(dpf(getContext(), 5f), capsuleRect.left);
            float capRight = Math.min(w - dpf(getContext(), 5f), capsuleRect.right);
            capsuleRect.set(capLeft, vPad, capRight, h - vPad);
            // Translucent active tab glass capsule driven by current style config
            LiquidGlassNavBarStyle.Config cfg = LiquidGlassNavBarStyle.getCachedConfig(getContext());
            styleRenderer.drawCapsule(canvas, getContext(), capsuleRect, liftFade, capsuleGlowBoost, w, h, cfg);
        }
    }

    /**
     * Unclipped 3D optical Liquid Glass water-drop lens rendered above the bottom navbar during
     * swipe-scrubbing and tap glides. Captures android.R.id.content safely and applies convex dome
     * magnification, strong curved bezel refraction, and vivid chromatic RGB rainbow dispersion.
     */
    private static final class FloatingLensOverlayView extends View {
        private final RectF lensRect = new RectF();
        private final RectF innerRect = new RectF();
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerDarkRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerLipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float lift = 0f;
        private float glow = 0f;
        private float tiltX = 0f;
        private float tiltY = -0.45f;
        private float touchX = -1f;
        private float touchY = -1f;
        private float touchGlow = 0f;
        private float lastLeft = -1f;
        private float lastTop = -1f;
        private float lastRight = -1f;
        private float lastBottom = -1f;

        // Cycle-free PixelCopy + BitmapShader + AGSL optical lens state (zero RenderNode cycles!)
        private Bitmap stripBitmap = null;
        private BitmapShader stripShader = null;
        private boolean stripReady = false;
        private boolean stripPending = false;
        private int stripWinLeft = 0;
        private int stripWinTop = 0;
        private final Matrix stripMatrix = new Matrix();
        private final Paint opticalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] tmpLoc = new int[2];
        private final int[] tmpWinLoc = new int[2];
        private final android.graphics.Rect copyRect = new android.graphics.Rect();
        private final float stripPadY;

        FloatingLensOverlayView(Context ctx) {
            super(ctx);
            setWillNotDraw(false);
            stripPadY = dpf(ctx, 18f);

            shadowPaint.setStyle(Paint.Style.FILL);
            shadowPaint.setColor(0xFF000000);

            innerDarkRimPaint.setStyle(Paint.Style.STROKE);
            innerDarkRimPaint.setStrokeWidth(dpf(ctx, 1.8f));

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dpf(ctx, 1.05f));

            innerLipPaint.setStyle(Paint.Style.STROKE);
            innerLipPaint.setStrokeWidth(dpf(ctx, 0.85f));
        }

        void markStripStale() {
            stripReady = false;
        }

        void preCaptureStrip(View dock) {
            if (getVisibility() == View.VISIBLE) return;
            requestStripCaptureIfNeeded(dock);
        }

        void requestStripCaptureIfNeeded(View dock) {
            if (stripPending || stripReady || dock == null) return;
            if (Build.VERSION.SDK_INT < 26 || Api29RenderHelper.isEmulatorOrLowEnd()) return;
            Activity act = findActivityFromContext(getContext());
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            Window win = act.getWindow();
            if (win == null || win.getDecorView() == null) return;
            int decorW = win.getDecorView().getWidth();
            int decorH = win.getDecorView().getHeight();
            if (decorW <= 0 || decorH <= 0 || dock.getHeight() <= 0) return;

            dock.getLocationInWindow(tmpLoc);
            int pad = Math.round(stripPadY);
            int left = 0;
            int top = Math.max(0, tmpLoc[1] - pad);
            int right = decorW;
            int bottom = Math.min(decorH, tmpLoc[1] + dock.getHeight() + pad);
            int cw = right - left;
            int ch = bottom - top;
            if (cw <= 8 || ch <= 8) return;

            try {
                if (stripBitmap == null || stripBitmap.getWidth() != cw || stripBitmap.getHeight() != ch) {
                    if (stripBitmap != null) stripBitmap.recycle();
                    stripBitmap = Bitmap.createBitmap(cw, ch, Bitmap.Config.ARGB_8888);
                    stripShader = new BitmapShader(stripBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                }
                copyRect.set(left, top, right, bottom);
                stripWinLeft = left;
                stripWinTop = top;
                stripPending = true;
                android.view.PixelCopy.request(win, copyRect, stripBitmap, new android.view.PixelCopy.OnPixelCopyFinishedListener() {
                    @Override
                    public void onPixelCopyFinished(int copyResult) {
                        stripPending = false;
                        if (copyResult == android.view.PixelCopy.SUCCESS && stripBitmap != null && !stripBitmap.isRecycled()) {
                            stripShader = new BitmapShader(stripBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                            stripReady = true;
                            invalidate();
                        }
                    }
                }, MAIN_HANDLER);
            } catch (Throwable t) {
                stripPending = false;
                android.util.Log.w(TAG, "PixelCopy lens capture skipped", t);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            stripReady = false;
            stripPending = false;
            stripShader = null;
            if (stripBitmap != null) {
                stripBitmap.recycle();
                stripBitmap = null;
            }
            super.onDetachedFromWindow();
        }

        void updateLens(float left, float top, float right, float bottom, float lift, float glow,
                        float tiltX, float tiltY, float touchX, float touchY, float touchGlow) {
            this.tiltX = tiltX;
            this.tiltY = tiltY;
            this.touchX = touchX;
            this.touchY = touchY;
            this.touchGlow = Math.max(0f, Math.min(1f, touchGlow));
            updateLens(left, top, right, bottom, lift, glow);
        }

        void updateLens(float left, float top, float right, float bottom, float lift, float glow) {
            float d = dpf(getContext(), 1f);
            int maxH = getHeight();
            if (maxH > 0) {
                float edgePad = 2.0f * d;
                if (bottom > maxH - edgePad) {
                    float shift = bottom - (maxH - edgePad);
                    top -= shift;
                    bottom -= shift;
                }
                if (top < edgePad) {
                    float shift = edgePad - top;
                    top += shift;
                    bottom += shift;
                }
            }
            this.lensRect.set(left, top, right, bottom);
            this.lift = Math.max(0f, Math.min(1f, lift));
            this.glow = Math.max(0f, Math.min(1f, glow));
            float inset = dpf(getContext(), 1.35f);
            this.innerRect.set(left + inset, top + inset, right - inset, bottom - inset);
            if (Math.abs(left - lastLeft) > 0.5f || Math.abs(top - lastTop) > 0.5f
                    || Math.abs(right - lastRight) > 0.5f || Math.abs(bottom - lastBottom) > 0.5f) {
                lastLeft = left;
                lastTop = top;
                lastRight = right;
                lastBottom = bottom;
                // Ultra-clear crystal center (zero milky white wash, zero neon painted halo!)
                bodyPaint.setShader(new LinearGradient(
                        0f, top, 0f, bottom,
                        new int[] { 0x0CFFFFFF, 0x02FFFFFF, 0x0AFFFFFF },
                        new float[] { 0f, 0.50f, 1f },
                        Shader.TileMode.CLAMP
                ));
                sheenPaint.setShader(new LinearGradient(
                        0f, top, 0f, top + (bottom - top) * 0.34f,
                        new int[] { 0x26FFFFFF, 0x08FFFFFF, 0x00FFFFFF },
                        new float[] { 0f, 0.45f, 1f },
                        Shader.TileMode.CLAMP
                ));
                // Subtle thick-glass dark inner refraction edge right inside the bright hairline rim
                innerDarkRimPaint.setShader(new LinearGradient(
                        0f, top, 0f, bottom,
                        new int[] { 0x38000000, 0x10000000, 0x34000000 },
                        new float[] { 0f, 0.50f, 1f },
                        Shader.TileMode.CLAMP
                ));
                // Crisp pure white/silver hairline specular outer rim matching video_20261230_095710.mp4
                borderPaint.setShader(new LinearGradient(
                        0f, top, 0f, bottom,
                        new int[] { 0xE6FFFFFF, 0x8AFFFFFF, 0xD8FFFFFF },
                        new float[] { 0f, 0.50f, 1f },
                        Shader.TileMode.CLAMP
                ));
                innerLipPaint.setShader(new LinearGradient(
                        0f, top, 0f, bottom,
                        new int[] { 0x52FFFFFF, 0x08FFFFFF, 0x34FFFFFF },
                        new float[] { 0f, 0.50f, 1f },
                        Shader.TileMode.CLAMP
                ));
            }
        }

        private boolean drawOpticalLensWithShader(Canvas canvas, float lensW, float lensH, float cornerR) {
            if (Build.VERSION.SDK_INT < 33 || !stripReady || stripShader == null
                    || stripBitmap == null || stripBitmap.isRecycled()) {
                return false;
            }
            try {
                getLocationInWindow(tmpWinLoc);
                float offX = (tmpWinLoc[0] + lensRect.left) - stripWinLeft;
                float offY = (tmpWinLoc[1] + lensRect.top) - stripWinTop;
                stripMatrix.reset();
                stripMatrix.setTranslate(-offX, -offY);
                stripShader.setLocalMatrix(stripMatrix);

                float bezelPx = Math.min(lensH * 0.34f, dpf(getContext(), 13.5f));
                // Crisp horizontal stadium pill refraction (bends letters at the thin rim without distorting interior)
                float refractPx = dpf(getContext(), 11.5f + 5.5f * lift);
                float dispPx = dpf(getContext(), 2.8f + 1.4f * lift);
                float localTouchX = Math.max(0f, Math.min(lensW, touchX - lensRect.left));
                float localTouchY = Math.max(0f, Math.min(lensH, touchY - lensRect.top));
                RuntimeShader lensAgsl = Api33LensShaderFactory.createLensShader(
                        lensW, lensH, cornerR, 0f, bezelPx, refractPx, dispPx, Math.max(0.25f, lift),
                        tiltX, tiltY, localTouchX, localTouchY, touchGlow);
                lensAgsl.setInputShader("uBackdrop", stripShader);
                opticalPaint.setShader(lensAgsl);

                int ns = canvas.save();
                canvas.translate(lensRect.left, lensRect.top);
                canvas.drawRoundRect(0f, 0f, lensW, lensH, cornerR, cornerR, opticalPaint);
                canvas.restoreToCount(ns);
                return true;
            } catch (Throwable t) {
                android.util.Log.w(TAG, "AGSL lens shader fallback", t);
                return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            if (sIsCapturingBackdrop) return;
            super.draw(canvas);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (sIsCapturingBackdrop) return;
            if (lift <= 0.01f || lensRect.width() <= 2f || lensRect.height() <= 2f) return;
            float r = lensRect.height() * 0.5f;
            float alphaFactor = Math.min(1f, lift * 1.15f);

            // 1. Soft layered ambient drop shadow underneath the lifted water-drop lens
            float d = dpf(getContext(), 1f);
            float yOff = 4.5f * d * lift;
            shadowPaint.setAlpha(Math.round(0x16 * alphaFactor));
            canvas.drawRoundRect(lensRect.left - 7f * d, lensRect.top + yOff - 2f * d, lensRect.right + 7f * d, lensRect.bottom + yOff + 7f * d, r + 7f * d, r + 7f * d, shadowPaint);
            shadowPaint.setAlpha(Math.round(0x28 * alphaFactor));
            canvas.drawRoundRect(lensRect.left - 3f * d, lensRect.top + yOff, lensRect.right + 3f * d, lensRect.bottom + yOff + 3f * d, r + 3f * d, r + 3f * d, shadowPaint);
            shadowPaint.setAlpha(Math.round(0x30 * alphaFactor));
            canvas.drawRoundRect(lensRect.left, lensRect.top + yOff, lensRect.right, lensRect.bottom + yOff, r, r, shadowPaint);

            // 2. Real cycle-free optical refracted/magnified/chromatic-dispersed glass lens (API 33+, PixelCopy)
            boolean drewOptical = drawOpticalLensWithShader(canvas, lensRect.width(), lensRect.height(), r);

            // 3. Crystal-clear specular dome sheen & crisp hairline rim (no painted neon rainbow ring!)
            bodyPaint.setAlpha(Math.round((drewOptical ? 70f : 140f) * alphaFactor));
            sheenPaint.setAlpha(Math.round(255f * Math.min(1f, alphaFactor * (0.70f + glow * 0.25f))));
            innerDarkRimPaint.setAlpha(Math.round((drewOptical ? 160f : 120f) * alphaFactor));
            borderPaint.setAlpha(Math.round(255f * alphaFactor));
            innerLipPaint.setAlpha(Math.round(255f * alphaFactor));

            canvas.drawRoundRect(lensRect, r, r, bodyPaint);
            canvas.drawRoundRect(lensRect, r, r, sheenPaint);
            float innerR = Math.max(4f, r - dpf(getContext(), 1.35f));
            canvas.drawRoundRect(innerRect, innerR, innerR, innerDarkRimPaint);
            canvas.drawRoundRect(innerRect, innerR, innerR, innerLipPaint);
            canvas.drawRoundRect(lensRect, r, r, borderPaint);
        }
    }

    // ==========================================
    // Genuine Liquid Glass Search Pill Drawable
    // ==========================================

    private static class LiquidGlassSearchDrawable extends Drawable {
        private final View host;
        private final RectF boundsRect = new RectF();
        private final RectF innerRect = new RectF();
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float focusProgress = 0f;
        private ValueAnimator focusAnimator;
        private int lastW = 0;
        private int lastH = 0;
        private int lastBorderColor = 0;
        private int lastBorderIntensity = -1;

        LiquidGlassSearchDrawable(View host) {
            this.host = host;
            Context ctx = host.getContext();
            shadowPaint.setColor(0x46000000);
            shadowPaint.setMaskFilter(new BlurMaskFilter(dpf(ctx, 8f), BlurMaskFilter.Blur.NORMAL));

            outerRimPaint.setStyle(Paint.Style.STROKE);
            outerRimPaint.setStrokeWidth(dpf(ctx, 1.2f));

            innerRimPaint.setStyle(Paint.Style.STROKE);
            innerRimPaint.setStrokeWidth(dpf(ctx, 0.9f));
        }

        void setFocusedState(boolean focused) {
            final float target = focused ? 1f : 0f;
            if (Math.abs(target - focusProgress) < 0.02f && (focusAnimator == null || !focusAnimator.isRunning())) {
                return;
            }
            if (focusAnimator != null) focusAnimator.cancel();
            final float start = focusProgress;
            focusAnimator = ValueAnimator.ofFloat(start, target);
            focusAnimator.setDuration(240L);
            focusAnimator.setInterpolator(new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f));
            focusAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator anim) {
                    focusProgress = (Float) anim.getAnimatedValue();
                    invalidateSelf();
                }
            });
            focusAnimator.start();
        }

        private void rebuildShaders(int w, int h) {
            lastW = w;
            lastH = h;
            if (w <= 0 || h <= 0) return;
            int sColor = getSearchBorderColorCached();
            int sInt = getSearchBorderIntensityCached();
            lastBorderColor = sColor;
            lastBorderIntensity = sInt;
            float f = Math.max(0f, Math.min(1f, sInt / 100f));
            int base = sColor & 0x00FFFFFF;
            int light = blendColors(base, 0xFFFFFF, 0.25f);
            int dark = blendColors(base, 0x000000, 0.14f);

            // Warm dark obsidian glass pill body
            bodyPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[] { 0xCC1E1814, 0xD8131112, 0xE60B0C10 },
                    new float[] { 0f, 0.52f, 1f },
                    Shader.TileMode.CLAMP
            ));

            // Soft tinted caustic sheen across upper-left glass curve
            sheenPaint.setShader(new LinearGradient(
                    0f, 0f, w * 0.45f, h * 0.78f,
                    new int[] { withAlphaRgb(light, Math.round(0x30 * f)), withAlphaRgb(base, Math.round(0x10 * f)), 0x00000000 },
                    new float[] { 0f, 0.42f, 1f },
                    Shader.TileMode.CLAMP
            ));

            // Customizable glowing outer rim border
            outerRimPaint.setShader(new LinearGradient(
                    0f, 0f, w * 0.50f, h,
                    new int[] { withAlphaRgb(base, Math.round(0xEC * f)), withAlphaRgb(dark, Math.round(0x6C * f)), withAlphaRgb(base, Math.round(0xBC * f)) },
                    new float[] { 0f, 0.52f, 1f },
                    Shader.TileMode.CLAMP
            ));

            // Subtle tinted inner specular lip
            innerRimPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[] { withAlphaRgb(light, Math.round(0x48 * f)), withAlphaRgb(base, Math.round(0x0C * f)), withAlphaRgb(base, Math.round(0x26 * f)) },
                    new float[] { 0f, 0.45f, 1f },
                    Shader.TileMode.CLAMP
            ));
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            int w = b.width();
            int h = b.height();
            if (w <= 0 || h <= 0) return;
            if (w != lastW || h != lastH
                    || getSearchBorderColorCached() != lastBorderColor
                    || getSearchBorderIntensityCached() != lastBorderIntensity) {
                rebuildShaders(w, h);
            }

            Context ctx = host.getContext();
            boundsRect.set(b);
            float r = h * 0.5f;

            int shadowSave = canvas.save();
            canvas.translate(0f, dpf(ctx, 2.5f));
            canvas.drawRoundRect(boundsRect, r, r, shadowPaint);
            canvas.restoreToCount(shadowSave);

            // Smoky warm obsidian glass pill body + diagonal orange caustic sheen
            canvas.drawRoundRect(boundsRect, r, r, bodyPaint);
            canvas.drawRoundRect(boundsRect, r, r, sheenPaint);

            // Inner specular lip
            float inset = dpf(ctx, 1.2f);
            innerRect.set(boundsRect.left + inset, boundsRect.top + inset, boundsRect.right - inset, boundsRect.bottom - inset);
            float innerR = Math.max(4f, r - inset);
            innerRimPaint.setAlpha(Math.round(170f + focusProgress * 80f));
            canvas.drawRoundRect(innerRect, innerR, innerR, innerRimPaint);

            // Crisp luminous orange outer border (brightens gently when active/focused)
            float strokeHalf = dpf(ctx, 0.65f);
            innerRect.set(boundsRect.left + strokeHalf, boundsRect.top + strokeHalf, boundsRect.right - strokeHalf, boundsRect.bottom - strokeHalf);
            outerRimPaint.setAlpha(Math.round(205f + focusProgress * 50f));
            canvas.drawRoundRect(innerRect, r - strokeHalf, r - strokeHalf, outerRimPaint);
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {}

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    private static class LiquidGlassRecentChipDrawable extends Drawable {
        private final float radius;
        private final float inset;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int lastColor = 0;
        private int lastIntensity = -1;

        LiquidGlassRecentChipDrawable(Context ctx, float radiusPx) {
            this.radius = radiusPx;
            float strokeW = dpf(ctx, 0.95f);
            float glowW = dpf(ctx, 2.0f);
            this.inset = glowW * 0.5f + dpf(ctx, 0.25f);

            fillPaint.setStyle(Paint.Style.FILL);
            sheenPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(strokeW);
            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeWidth(glowW);
        }

        private void ensureShaders(int sColor, int sInt) {
            if (rect.width() <= 0f || rect.height() <= 0f) return;
            if (sColor == lastColor && sInt == lastIntensity) return;
            lastColor = sColor;
            lastIntensity = sInt;
            float f = Math.max(0f, Math.min(1f, sInt / 100f));
            int base = sColor & 0x00FFFFFF;
            int mid = blendColors(base, 0x808080, 0.20f);
            fillPaint.setShader(new LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    new int[] { 0xD81A1716, 0xE60E0F14 },
                    new float[] { 0f, 1f },
                    Shader.TileMode.CLAMP
            ));
            sheenPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.left + rect.width() * 0.35f, rect.bottom,
                    new int[] { withAlphaRgb(base, Math.round(0x1C * f)), 0x06FFFFFF, 0x00000000 },
                    new float[] { 0f, 0.45f, 1f },
                    Shader.TileMode.CLAMP
            ));
            rimPaint.setShader(new LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    new int[] { withAlphaRgb(base, Math.round(0x9E * f)), withAlphaRgb(mid, Math.round(0x38 * f)), withAlphaRgb(base, Math.round(0x6E * f)) },
                    new float[] { 0f, 0.5f, 1f },
                    Shader.TileMode.CLAMP
            ));
            glowPaint.setShader(new LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    new int[] { withAlphaRgb(base, Math.round(0x26 * f)), withAlphaRgb(base, Math.round(0x0A * f)), withAlphaRgb(base, Math.round(0x1E * f)) },
                    new float[] { 0f, 0.5f, 1f },
                    Shader.TileMode.CLAMP
            ));
        }

        @Override
        protected void onBoundsChange(android.graphics.Rect b) {
            super.onBoundsChange(b);
            if (b.width() <= 0 || b.height() <= 0) return;
            rect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
            lastIntensity = -1;
            ensureShaders(getSearchBorderColorCached(), getSearchBorderIntensityCached());
        }

        @Override
        public void draw(Canvas canvas) {
            float w = rect.width();
            float h = rect.height();
            if (w <= 0f || h <= 0f) return;
            int sInt = getSearchBorderIntensityCached();
            ensureShaders(getSearchBorderColorCached(), sInt);
            float r = Math.min(radius, Math.min(w, h) * 0.5f);
            canvas.drawRoundRect(rect, r, r, fillPaint);
            canvas.drawRoundRect(rect, r, r, sheenPaint);
            if (sInt > 0) {
                canvas.drawRoundRect(rect, r, r, glowPaint);
                canvas.drawRoundRect(rect, r, r, rimPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {}

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    private static class RecentClockDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        RecentClockDrawable(Context ctx) {
            paint.setColor(withAlphaRgb(getSearchBorderColorCached(), 0xDD));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.4f, dpf(ctx, 1.45f)));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            paint.setColor(withAlphaRgb(getSearchBorderColorCached(),
                    getSearchBorderIntensityCached() > 0 ? 0xDD : 0xB8));
            android.graphics.Rect b = getBounds();
            float s = Math.min(b.width(), b.height());
            if (s <= 0f) return;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float r = s * 0.40f;
            canvas.drawCircle(cx, cy, r, paint);
            canvas.drawLine(cx, cy - r * 0.48f, cx, cy + r * 0.06f, paint);
            canvas.drawLine(cx, cy + r * 0.06f, cx + r * 0.36f, cy + r * 0.24f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    // ==========================================
    // Isolated GPU Blur + AGSL Optical Refraction Helpers (API 29 / 31 / 33)
    // ==========================================

    private static class Api29RenderHelper {
        static Object createNode(String name) {
            return new RenderNode(name);
        }

        static void configureEffect(
                Object nodeObj,
                int nodeW,
                int nodeH,
                float pillW,
                float pillH,
                float cornerRadius,
                float bleedPx,
                float blurRadiusPx,
                float bezelWidthPx,
                float refractPx,
                float dispersionPx,
                float tintStrength,
                float fresnelStrength,
                float lightDirX,
                float lightDirY,
                float touchX,
                float touchY,
                float touchGlow,
                float adaptiveLuma,
                float adaptiveBusy,
                float formation
        ) {
            RenderNode node = (RenderNode) nodeObj;
            node.setPosition(0, 0, nodeW, nodeH);
            node.setClipToBounds(true);
            if (isEmulatorOrLowEnd()) {
                return;
            }
            boolean hasBlur = blurRadiusPx >= 0.75f;
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    RuntimeShader agsl = Api33ShaderFactory.createLiquidGlassShader(
                            pillW, pillH, cornerRadius, bleedPx, bezelWidthPx, refractPx, dispersionPx,
                            tintStrength, fresnelStrength, lightDirX, lightDirY,
                            touchX, touchY, touchGlow, adaptiveLuma, adaptiveBusy, formation);
                    RenderEffect glass = RenderEffect.createRuntimeShaderEffect(agsl, "uBackdrop");
                    if (hasBlur) {
                        RenderEffect blur = RenderEffect.createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP);
                        node.setRenderEffect(RenderEffect.createChainEffect(glass, blur));
                    } else {
                        node.setRenderEffect(glass);
                    }
                    return;
                } catch (Throwable t) {
                    android.util.Log.w(TAG, "AGSL RuntimeShader fallback to RenderEffect blur", t);
                }
            }
            if (Build.VERSION.SDK_INT >= 31) {
                if (hasBlur) {
                    node.setRenderEffect(RenderEffect.createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP));
                } else {
                    node.setRenderEffect(null);
                }
            }
        }

        private static Boolean sIsEmulatorOrLowEnd = null;

        static boolean isEmulatorOrLowEnd() {
            if (sIsEmulatorOrLowEnd != null) return sIsEmulatorOrLowEnd;
            boolean result = false;
            try {
                String fp = (Build.FINGERPRINT != null ? Build.FINGERPRINT : "").toLowerCase();
                String model = (Build.MODEL != null ? Build.MODEL : "").toLowerCase();
                String mfg = (Build.MANUFACTURER != null ? Build.MANUFACTURER : "").toLowerCase();
                String hw = (Build.HARDWARE != null ? Build.HARDWARE : "").toLowerCase();
                String prod = (Build.PRODUCT != null ? Build.PRODUCT : "").toLowerCase();
                result = fp.contains("generic") || fp.contains("vbox")
                        || model.contains("emulator") || model.contains("android sdk") || model.contains("bluestacks")
                        || mfg.contains("genymotion") || mfg.contains("bluestacks")
                        || hw.contains("goldfish") || hw.contains("ranchu") || hw.contains("vbox")
                        || prod.contains("sdk") || prod.contains("emulator") || prod.contains("bluestacks")
                        || Runtime.getRuntime().availableProcessors() <= 2;
            } catch (Throwable ignored) {}
            sIsEmulatorOrLowEnd = result;
            return result;
        }

        static boolean recordBackdrop(Object nodeObj, View source, int w, int h, float tx, float ty) {
            RenderNode node = (RenderNode) nodeObj;
            Canvas rec = node.beginRecording(w, h);
            try {
                rec.translate(tx, ty);
                source.draw(rec);
                return true;
            } catch (Throwable t) {
                return false;
            } finally {
                node.endRecording();
            }
        }

        static boolean drawNode(Canvas canvas, Object nodeObj) {
            RenderNode node = (RenderNode) nodeObj;
            if (!node.hasDisplayList()) return false;
            canvas.drawRenderNode(node);
            return true;
        }
    }

    private static class Api33ShaderFactory {
        // Video-faithful Apple Liquid Glass AGSL shader:
        // - True curved-capsule convex optical lensing (warps interior + strong bezel bend instead of smearing)
        // - Chromatic RGB edge dispersion along curved glass normal
        // - Virtual specular lights reactive to device tilt (uLightDir)
        // - Adaptive tint flipping light/dark & protecting readability over busy text (uAdaptiveLuma/Busy)
        // - Interactive internal under-finger caustic light (uTouchPos/Glow)
        // - Formation reveal ramp (uFormation 0..1 turns up bending so glass forms out of the screen)
        private static final String LIQUID_GLASS_AGSL =
                "uniform shader uBackdrop;\n" +
                "uniform float2 uSize;\n" +
                "uniform float uCorner;\n" +
                "uniform float uBleed;\n" +
                "uniform float uBezel;\n" +
                "uniform float uRefract;\n" +
                "uniform float uDispersion;\n" +
                "uniform float uTintStrength;\n" +
                "uniform float uFresnelStrength;\n" +
                "uniform float2 uLightDir;\n" +
                "uniform float2 uTouchPos;\n" +
                "uniform float uTouchGlow;\n" +
                "uniform float uAdaptiveLuma;\n" +
                "uniform float uAdaptiveBusy;\n" +
                "uniform float uFormation;\n" +
                "half4 main(float2 fragCoord) {\n" +
                "    float2 localPos = fragCoord - float2(uBleed);\n" +
                "    float2 halfExt = max(uSize * 0.5, float2(1.0));\n" +
                "    float r = min(uCorner, min(halfExt.x, halfExt.y));\n" +
                "    float2 p = localPos - halfExt;\n" +
                "    float2 q = abs(p) - (halfExt - r);\n" +
                "    float dist = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n" +
                "    float2 wq = max(q, 0.0);\n" +
                "    float2 grad = (length(wq) > 0.001)\n" +
                "        ? (sign(p) * normalize(wq))\n" +
                "        : float2(q.x > q.y ? sign(p.x) : 0.0, q.y >= q.x ? sign(p.y) : 0.0);\n" +
                "    float form = clamp(uFormation, 0.0, 1.0);\n" +
                "    float minDim = max(min(halfExt.x, halfExt.y), 1.0);\n" +
                "    float dome = clamp(-dist / minDim, 0.0, 1.0);\n" +
                "    float bezel = smoothstep(-max(uBezel, 1.0), 0.0, dist);\n" +
                "    // Interior convex glass magnification + strong curved superellipse rim bend\n" +
                "    float2 domePull = -p * (0.045 * form * (0.25 + 0.75 * dome));\n" +
                "    float refractAmt = pow(max(bezel, 0.0001), 1.45) * uRefract * form;\n" +
                "    float2 baseSample = fragCoord + domePull - grad * refractAmt;\n" +
                "    float2 minUv = float2(2.0);\n" +
                "    float2 maxUv = max(minUv, uSize + float2(uBleed * 2.0 - 2.0));\n" +
                "    float disp = (0.18 + 0.82 * bezel) * uDispersion * form;\n" +
                "    half4 bgCenter = uBackdrop.eval(clamp(baseSample, minUv, maxUv));\n" +
                "    float srcA = float(bgCenter.a);\n" +
                "    if (srcA <= 0.005) {\n" +
                "        return half4(0.0);\n" +
                "    }\n" +
                "    half3 bgPremul;\n" +
                "    bgPremul.r = uBackdrop.eval(clamp(baseSample - grad * disp, minUv, maxUv)).r;\n" +
                "    bgPremul.g = bgCenter.g;\n" +
                "    bgPremul.b = uBackdrop.eval(clamp(baseSample + grad * disp, minUv, maxUv)).b;\n" +
                "    half3 bg = clamp(bgPremul / half(max(srcA, 0.005)), half3(0.0), half3(1.0));\n" +
                "    // Adaptive contrast shift: light airy glaze on bright pages, subtle depth over busy text\n" +
                "    float luma = dot(float3(bg), float3(0.299, 0.587, 0.114));\n" +
                "    float adaptTarget = (uAdaptiveLuma > 0.58 && uTintStrength < 0.09) ? 1.0 : 0.0;\n" +
                "    half3 tintCol = mix(half3(0.06, 0.07, 0.10), half3(0.96, 0.97, 1.0), half(adaptTarget));\n" +
                "    float busyBoost = clamp(uAdaptiveBusy, 0.0, 1.0) * 0.10;\n" +
                "    float tintMix = clamp((uTintStrength * mix(0.65, 1.35, clamp(luma, 0.0, 1.0)) + busyBoost) * form, 0.0, 0.55);\n" +
                "    half3 col = mix(bg, tintCol, half(tintMix));\n" +
                "    // Tilt-reactive virtual specular light along curved Fresnel rim\n" +
                "    float lLen = length(uLightDir);\n" +
                "    float2 lDir = (lLen > 0.001) ? (uLightDir / lLen) : float2(0.0, -1.0);\n" +
                "    float specAlign = clamp(dot(grad, lDir) * 0.5 + 0.5, 0.0, 1.0);\n" +
                "    float fresnel = pow(max(bezel, 0.0001), 2.0) * uFresnelStrength * form;\n" +
                "    float topLight = clamp(0.60 - (p.y / max(uSize.y, 1.0)), 0.0, 1.0);\n" +
                "    col += half3(fresnel * (0.06 + 0.18 * specAlign + 0.10 * topLight));\n" +
                "    // Under-finger internal caustic illumination\n" +
                "    if (uTouchGlow > 0.005) {\n" +
                "        float tDist = length(localPos - uTouchPos);\n" +
                "        float tRad = max(uSize.y * 1.45, 48.0);\n" +
                "        float glow = exp(-(tDist * tDist) / (tRad * tRad * 0.35)) * clamp(uTouchGlow, 0.0, 1.0);\n" +
                "        col += half3(0.95, 0.98, 1.0) * half(glow * 0.09);\n" +
                "    }\n" +
                "    col = clamp(col, half3(0.0), half3(1.0));\n" +
                "    float aa = 1.0 - smoothstep(-1.0, 0.75, dist);\n" +
                "    float outAlpha = srcA * aa;\n" +
                "    return half4(col * half(outAlpha), half(outAlpha));\n" +
                "}\n";

        static RuntimeShader createLiquidGlassShader(
                float w, float h, float corner, float bleed, float bezel, float refract, float dispersion,
                float tintStrength, float fresnelStrength,
                float lightDirX, float lightDirY,
                float touchX, float touchY, float touchGlow,
                float adaptiveLuma, float adaptiveBusy, float formation) {
            RuntimeShader shader = new RuntimeShader(LIQUID_GLASS_AGSL);
            shader.setFloatUniform("uSize", w, h);
            shader.setFloatUniform("uCorner", corner);
            shader.setFloatUniform("uBleed", bleed);
            shader.setFloatUniform("uBezel", bezel);
            shader.setFloatUniform("uRefract", refract);
            shader.setFloatUniform("uDispersion", dispersion);
            shader.setFloatUniform("uTintStrength", tintStrength);
            shader.setFloatUniform("uFresnelStrength", fresnelStrength);
            shader.setFloatUniform("uLightDir", lightDirX, lightDirY);
            shader.setFloatUniform("uTouchPos", touchX, touchY);
            shader.setFloatUniform("uTouchGlow", touchGlow);
            shader.setFloatUniform("uAdaptiveLuma", adaptiveLuma);
            shader.setFloatUniform("uAdaptiveBusy", adaptiveBusy);
            shader.setFloatUniform("uFormation", formation);
            return shader;
        }
    }

    /**
     * Dedicated AGSL 3D water-drop convex lens shader matching video_20261230_095710.mp4:
     * - Clean interior convex dome magnification (~1.12x)
     * - Strong superellipse curved bezel refraction bending real letters/icons right at the rim
     * - True pixel-derived RGB chromatic dispersion strictly along the outer curved bezel (no fake neon paint!)
     * - Subtle 3D glass thickness darkening band just inside a crisp hairline specular white rim
     */
    private static class Api33LensShaderFactory {
        private static final String LENS_AGSL =
                "uniform shader uBackdrop;\n" +
                "uniform float2 uSize;\n" +
                "uniform float uCorner;\n" +
                "uniform float uBleed;\n" +
                "uniform float uBezel;\n" +
                "uniform float uRefract;\n" +
                "uniform float uDispersion;\n" +
                "uniform float uLift;\n" +
                "uniform float2 uLightDir;\n" +
                "uniform float2 uTouchPos;\n" +
                "uniform float uTouchGlow;\n" +
                "half4 main(float2 fragCoord) {\n" +
                "    float2 localPos = fragCoord - float2(uBleed);\n" +
                "    float2 halfExt = max(uSize * 0.5, float2(1.0));\n" +
                "    float r = min(uCorner, min(halfExt.x, halfExt.y));\n" +
                "    float2 p = localPos - halfExt;\n" +
                "    float2 q = abs(p) - (halfExt - r);\n" +
                "    float dist = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n" +
                "    if (dist > 1.5) {\n" +
                "        return half4(0.0);\n" +
                "    }\n" +
                "    float2 wq = max(q, 0.0);\n" +
                "    float2 grad = (length(wq) > 0.001)\n" +
                "        ? (sign(p) * normalize(wq))\n" +
                "        : float2(q.x > q.y ? sign(p.x) : 0.0, q.y >= q.x ? sign(p.y) : 0.0);\n" +
                "    float minDim = max(min(halfExt.x, halfExt.y), 1.0);\n" +
                "    float dome = clamp(-dist / minDim, 0.0, 1.0);\n" +
                "    // Gentle uniform interior magnification (keeps wide horizontal stadium capsule sharp, not stretched)\n" +
                "    float2 magNorm = float2(p.x / max(halfExt.x, 1.0), p.y / max(halfExt.y, 1.0));\n" +
                "    float2 centerPull = -magNorm * minDim * (0.068 * uLift * (0.45 + 0.55 * dome));\n" +
                "    float bezel = smoothstep(-max(uBezel, 1.0), 0.0, dist);\n" +
                "    // Strong curved glass rim bending (bends text/icons right inside the edge like real thick glass)\n" +
                "    float refractAmt = pow(max(bezel, 0.0001), 1.85) * uRefract * uLift;\n" +
                "    float2 baseSample = fragCoord + centerPull - grad * refractAmt;\n" +
                "    // Pure pixel-derived RGB chromatic dispersion ONLY at the curved outer bezel\n" +
                "    float disp = pow(max(bezel, 0.0001), 2.25) * uDispersion * uLift;\n" +
                "    half4 bgC = uBackdrop.eval(baseSample);\n" +
                "    float a = max(float(bgC.a), 0.0);\n" +
                "    half3 rgbPremul;\n" +
                "    rgbPremul.r = uBackdrop.eval(baseSample - grad * disp).r;\n" +
                "    rgbPremul.g = bgC.g;\n" +
                "    rgbPremul.b = uBackdrop.eval(baseSample + grad * disp).b;\n" +
                "    half3 col = (a > 0.005) ? clamp(rgbPremul / half(a), half3(0.0), half3(1.0)) : half3(0.0);\n" +
                "    // Subtle 3D glass thickness dark band right inside the outer hairline highlight\n" +
                "    float thickDark = smoothstep(0.54, 0.80, bezel) * (1.0 - smoothstep(0.84, 0.98, bezel));\n" +
                "    col *= half(1.0 - 0.16 * thickDark * uLift);\n" +
                "    // Crisp hairline specular white rim (strongest at top & bottom curves, tilt-reactive)\n" +
                "    float lLen = length(uLightDir);\n" +
                "    float2 lDir = (lLen > 0.001) ? (uLightDir / lLen) : float2(0.0, -1.0);\n" +
                "    float specAlign = clamp(abs(dot(grad, lDir)) * 0.55 + abs(grad.y) * 0.45, 0.0, 1.0);\n" +
                "    float hairline = pow(max(bezel, 0.0001), 5.0);\n" +
                "    col += half3(hairline * (0.18 + 0.24 * specAlign) * uLift);\n" +
                "    // Ultra-subtle internal glass glint under finger (keeps center crystal clear)\n" +
                "    if (uTouchGlow > 0.005) {\n" +
                "        float tDist = length(localPos - uTouchPos);\n" +
                "        float tRad = max(uSize.y * 1.1, 40.0);\n" +
                "        float tg = exp(-(tDist * tDist) / (tRad * tRad * 0.35)) * clamp(uTouchGlow, 0.0, 1.0);\n" +
                "        col += half3(0.95, 0.98, 1.0) * half(tg * 0.07);\n" +
                "    }\n" +
                "    col = clamp(col, half3(0.0), half3(1.0));\n" +
                "    float aa = 1.0 - smoothstep(-1.0, 0.75, dist);\n" +
                "    float outA = max(a, clamp(hairline * 0.55 * uLift, 0.0, 0.75)) * aa;\n" +
                "    return half4(col * half(outA), half(outA));\n" +
                "}\n";

        static RuntimeShader createLensShader(
                float w, float h, float corner, float bleed, float bezel, float refract, float dispersion, float lift,
                float lightDirX, float lightDirY, float touchX, float touchY, float touchGlow) {
            RuntimeShader shader = new RuntimeShader(LENS_AGSL);
            shader.setFloatUniform("uSize", w, h);
            shader.setFloatUniform("uCorner", corner);
            shader.setFloatUniform("uBleed", bleed);
            shader.setFloatUniform("uBezel", bezel);
            shader.setFloatUniform("uRefract", refract);
            shader.setFloatUniform("uDispersion", dispersion);
            shader.setFloatUniform("uLift", lift);
            shader.setFloatUniform("uLightDir", lightDirX, lightDirY);
            shader.setFloatUniform("uTouchPos", touchX, touchY);
            shader.setFloatUniform("uTouchGlow", touchGlow);
            return shader;
        }
    }

    // ==========================================
    // Fast Linear-Time StackBlur for API 26-28 / Software Fallback
    // ==========================================

    public static void fastStackBlur(Bitmap bitmap, int radius) {
        if (radius < 1) return;
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int[] pix = new int[w * h];
        bitmap.getPixels(pix, 0, w, 0, 0, w, h);

        int wm = w - 1;
        int hm = h - 1;
        int wh = w * h;
        int div = radius + radius + 1;

        int[] r = new int[wh];
        int[] g = new int[wh];
        int[] b = new int[wh];
        int rsum, gsum, bsum, x, y, i, p, yp, yi, yw;
        int[] vmin = new int[Math.max(w, h)];

        int divsum = (div + 1) >> 1;
        divsum *= divsum;
        int[] dv = new int[256 * divsum];
        for (i = 0; i < 256 * divsum; i++) {
            dv[i] = (i / divsum);
        }

        yw = yi = 0;
        int[][] stack = new int[div][3];
        int stackpointer;
        int stackstart;
        int[] sir;
        int rbs;
        int r1 = radius + 1;
        int routsum, goutsum, boutsum;
        int rinsum, ginsum, binsum;

        for (y = 0; y < h; y++) {
            rinsum = ginsum = binsum = routsum = goutsum = boutsum = rsum = gsum = bsum = 0;
            for (i = -radius; i <= radius; i++) {
                p = pix[yi + Math.min(wm, Math.max(i, 0))];
                sir = stack[i + radius];
                sir[0] = (p & 0xff0000) >> 16;
                sir[1] = (p & 0x00ff00) >> 8;
                sir[2] = (p & 0x0000ff);
                rbs = r1 - Math.abs(i);
                rsum += sir[0] * rbs;
                gsum += sir[1] * rbs;
                bsum += sir[2] * rbs;
                if (i > 0) {
                    rinsum += sir[0];
                    ginsum += sir[1];
                    binsum += sir[2];
                } else {
                    routsum += sir[0];
                    goutsum += sir[1];
                    boutsum += sir[2];
                }
            }
            stackpointer = radius;
            for (x = 0; x < w; x++) {
                r[yi] = dv[rsum];
                g[yi] = dv[gsum];
                b[yi] = dv[bsum];

                rsum -= routsum;
                gsum -= goutsum;
                bsum -= boutsum;

                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];

                routsum -= sir[0];
                goutsum -= sir[1];
                boutsum -= sir[2];

                if (y == 0) {
                    vmin[x] = Math.min(x + radius + 1, wm);
                }
                p = pix[yw + vmin[x]];
                sir[0] = (p & 0xff0000) >> 16;
                sir[1] = (p & 0x00ff00) >> 8;
                sir[2] = (p & 0x0000ff);

                rinsum += sir[0];
                ginsum += sir[1];
                binsum += sir[2];

                rsum += rinsum;
                gsum += ginsum;
                bsum += binsum;

                stackpointer = (stackpointer + 1) % div;
                sir = stack[stackpointer % div];

                routsum += sir[0];
                goutsum += sir[1];
                boutsum += sir[2];

                rinsum -= sir[0];
                ginsum -= sir[1];
                binsum -= sir[2];

                yi++;
            }
            yw += w;
        }
        for (x = 0; x < w; x++) {
            rinsum = ginsum = binsum = routsum = goutsum = boutsum = rsum = gsum = bsum = 0;
            yp = -radius * w;
            for (i = -radius; i <= radius; i++) {
                yi = Math.max(0, yp) + x;
                sir = stack[i + radius];
                sir[0] = r[yi];
                sir[1] = g[yi];
                sir[2] = b[yi];
                rbs = r1 - Math.abs(i);
                rsum += r[yi] * rbs;
                gsum += g[yi] * rbs;
                bsum += b[yi] * rbs;
                if (i > 0) {
                    rinsum += sir[0];
                    ginsum += sir[1];
                    binsum += sir[2];
                } else {
                    routsum += sir[0];
                    goutsum += sir[1];
                    boutsum += sir[2];
                }
                if (i < hm) {
                    yp += w;
                }
            }
            yi = x;
            stackpointer = radius;
            for (y = 0; y < h; y++) {
                pix[yi] = (0xff000000 & pix[yi]) | (dv[rsum] << 16) | (dv[gsum] << 8) | dv[bsum];

                rsum -= routsum;
                gsum -= goutsum;
                bsum -= boutsum;

                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];

                routsum -= sir[0];
                goutsum -= sir[1];
                boutsum -= sir[2];

                if (x == 0) {
                    vmin[y] = Math.min(y + r1, hm) * w;
                }
                p = x + vmin[y];
                sir[0] = r[p];
                sir[1] = g[p];
                sir[2] = b[p];

                rinsum += sir[0];
                ginsum += sir[1];
                binsum += sir[2];

                rsum += rinsum;
                gsum += ginsum;
                bsum += binsum;

                stackpointer = (stackpointer + 1) % div;
                sir = stack[stackpointer];

                routsum += sir[0];
                goutsum += sir[1];
                boutsum += sir[2];

                rinsum -= sir[0];
                ginsum -= sir[1];
                binsum -= sir[2];

                yi += w;
            }
        }
        bitmap.setPixels(pix, 0, w, 0, 0, w, h);
    }
}
