package app.frostedglass.extension.hub;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.frostedglass.extension.FrostedGlassManager;
import app.frostedglass.extension.LiquidGlassDrawable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Unified, modular tabbed in-app controls overlay.
 * Each enabled universal patch registers its own tab (Glass, Speed, Startup, Network).
 * Opened via a tiny draggable glass button or a 3-finger tap anywhere.
 */
public final class UniversalHub {

    public static final Object HUB_VIEW_TAG = new Object();

    public interface TabProvider {
        String getTabTitle();
        int getOrder();
        View createContentView(Activity activity, Runnable refreshHub);
    }

    private static final String PREFS_NAME = "universal_hub_prefs";
    private static final String KEY_SHOW_BUTTON = "show_floating_button";
    private static final String KEY_BUTTON_Y = "button_y_fraction";

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final List<TabProvider> TABS = new ArrayList<>();
    private static long lastDialogOpenMs = 0L;
    private static int lastSelectedTab = 0;

    private UniversalHub() {
    }

    public static synchronized void registerTab(TabProvider provider) {
        if (provider == null) {
            return;
        }
        for (int i = 0; i < TABS.size(); i++) {
            if (TABS.get(i).getTabTitle().equals(provider.getTabTitle())) {
                TABS.set(i, provider);
                return;
            }
        }
        TABS.add(provider);
        Collections.sort(TABS, new Comparator<TabProvider>() {
            @Override
            public int compare(TabProvider a, TabProvider b) {
                return Integer.compare(a.getOrder(), b.getOrder());
            }
        });
    }

    public static void ensureInstalled(Application application) {
        if (application == null || !INSTALLED.compareAndSet(false, true)) {
            return;
        }
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                attach(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                attach(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                attach(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    public static boolean isShowFloatingButton(Activity activity) {
        return activity.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)
                .getBoolean(KEY_SHOW_BUTTON, true);
    }

    public static void setShowFloatingButton(Activity activity, boolean show) {
        activity.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_SHOW_BUTTON, show)
                .apply();
        syncFloatingButton(activity);
    }

    private static float getButtonYFraction(Activity activity) {
        float v = activity.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)
                .getFloat(KEY_BUTTON_Y, 0.45f);
        return Math.max(0.08f, Math.min(0.88f, v));
    }

    private static void setButtonYFraction(Activity activity, float fraction) {
        activity.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)
                .edit()
                .putFloat(KEY_BUTTON_Y, Math.max(0.08f, Math.min(0.88f, fraction)))
                .apply();
    }

    public static void attach(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            installThreeFingerTrigger(activity);
            syncFloatingButton(activity);
        } catch (Throwable ignored) {
        }
    }

    public static void syncFloatingButton(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            View decor = window.getDecorView();
            if (!(decor instanceof ViewGroup)) {
                return;
            }
            ViewGroup decorGroup = (ViewGroup) decor;
            View existing = findFloatingButton(decorGroup);
            boolean shouldShow = isShowFloatingButton(activity) && !TABS.isEmpty();

            if (!shouldShow) {
                if (existing != null) {
                    decorGroup.removeView(existing);
                }
                return;
            }

            if (existing != null) {
                existing.bringToFront();
                updateFloatingButtonStyle(activity, existing);
                return;
            }

            float density = activity.getResources().getDisplayMetrics().density;
            int sizePx = Math.round(38f * density);
            int marginEndPx = Math.round(8f * density);
            int screenHeight = activity.getResources().getDisplayMetrics().heightPixels;
            int topMargin = Math.round(screenHeight * getButtonYFraction(activity));

            TextView pill = new TextView(activity);
            pill.setTag(HUB_VIEW_TAG);
            pill.setText("\u2726");
            pill.setTextColor(0xE6FFFFFF);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            pill.setGravity(Gravity.CENTER);
            pill.setElevation(12f * density);

            Drawable pillBg = null;
            try {
                pillBg = FrostedGlassManager.createHubGlassDrawable(
                        activity, pill, LiquidGlassDrawable.SurfaceKind.FLOATING_PILL, 20f, true, 0);
            } catch (Throwable ignored) {
            }
            if (pillBg == null) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(0x66161B26);
                bg.setStroke(Math.max(1, Math.round(1f * density)), 0x66FFFFFF);
                pillBg = bg;
            }
            pill.setBackground(pillBg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sizePx, sizePx);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = topMargin;
            lp.rightMargin = marginEndPx;
            pill.setLayoutParams(lp);

            final int touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
            pill.setOnTouchListener(new View.OnTouchListener() {
                private float downRawY;
                private int startTopMargin;
                private boolean dragged;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) v.getLayoutParams();
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downRawY = event.getRawY();
                            startTopMargin = params.topMargin;
                            dragged = false;
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            float dy = event.getRawY() - downRawY;
                            if (Math.abs(dy) > touchSlop) {
                                dragged = true;
                            }
                            if (dragged) {
                                int maxTop = Math.max(sizePx, decorGroup.getHeight() - sizePx - Math.round(24f * density));
                                int newTop = Math.max(Math.round(36f * density), Math.min(maxTop, Math.round(startTopMargin + dy)));
                                params.topMargin = newTop;
                                v.setLayoutParams(params);
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                            if (dragged) {
                                int totalH = Math.max(1, decorGroup.getHeight());
                                setButtonYFraction(activity, params.topMargin / (float) totalH);
                            } else {
                                showDialog(activity);
                            }
                            return true;
                        default:
                            return false;
                    }
                }
            });

            decorGroup.addView(pill);
        } catch (Throwable ignored) {
        }
    }

    public static void refreshFloatingButtonStyle(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            View existing = findFloatingButton((ViewGroup) decor);
            if (existing != null) {
                updateFloatingButtonStyle(activity, existing);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void updateFloatingButtonStyle(Activity activity, View pill) {
        try {
            Drawable pillBg = FrostedGlassManager.createHubGlassDrawable(
                    activity, pill, LiquidGlassDrawable.SurfaceKind.FLOATING_PILL, 20f, true, 0);
            if (pillBg != null) {
                pill.setBackground(pillBg);
            }
        } catch (Throwable ignored) {
        }
    }

    private static View findFloatingButton(ViewGroup decorGroup) {
        for (int i = decorGroup.getChildCount() - 1; i >= 0; i--) {
            View child = decorGroup.getChildAt(i);
            if (child != null && child.getTag() == HUB_VIEW_TAG) {
                return child;
            }
        }
        return null;
    }

    private static void installThreeFingerTrigger(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            Window.Callback current = window.getCallback();
            if (current == null || current instanceof HubGestureCallback) {
                return;
            }
            window.setCallback(new HubGestureCallback(current, activity));
        } catch (Throwable ignored) {
        }
    }

    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        List<TabProvider> snapshot;
        synchronized (UniversalHub.class) {
            if (TABS.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<>(TABS);
        }

        long now = SystemClock.uptimeMillis();
        if (now - lastDialogOpenMs < 400L) {
            return;
        }
        lastDialogOpenMs = now;

        try {
            float density = activity.getResources().getDisplayMetrics().density;
            int pad = Math.round(14f * density);

            LinearLayout container = new LinearLayout(activity);
            container.setOrientation(LinearLayout.VERTICAL);

            // Tab bar (only shown when 2+ patches are active)
            HorizontalScrollView tabScroll = new HorizontalScrollView(activity);
            tabScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout tabBar = new LinearLayout(activity);
            tabBar.setOrientation(LinearLayout.HORIZONTAL);
            tabBar.setPadding(pad, Math.round(8f * density), pad, Math.round(4f * density));
            tabScroll.addView(tabBar);
            if (snapshot.size() > 1) {
                container.addView(tabScroll);
            }

            ScrollView contentScroll = new ScrollView(activity);
            FrameLayout contentHost = new FrameLayout(activity);
            contentHost.setPadding(pad, Math.round(6f * density), pad, Math.round(8f * density));
            contentScroll.addView(contentHost);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.56f)
            );
            container.addView(contentScroll, scrollLp);

            final Button[] tabButtons = new Button[snapshot.size()];
            if (lastSelectedTab >= snapshot.size()) {
                lastSelectedTab = 0;
            }

            final Runnable[] renderCurrentTab = new Runnable[1];
            renderCurrentTab[0] = () -> {
                contentHost.removeAllViews();
                TabProvider active = snapshot.get(lastSelectedTab);
                View tabView = active.createContentView(activity, () -> renderCurrentTab[0].run());
                if (tabView != null) {
                    contentHost.addView(tabView);
                }
                for (int i = 0; i < tabButtons.length; i++) {
                    Button btn = tabButtons[i];
                    if (btn == null) continue;
                    boolean selected = (i == lastSelectedTab);
                    Drawable tabBg = null;
                    try {
                        tabBg = FrostedGlassManager.createHubGlassDrawable(
                                activity,
                                btn,
                                selected ? LiquidGlassDrawable.SurfaceKind.TINTED_BUTTON : LiquidGlassDrawable.SurfaceKind.BUTTON,
                                18f,
                                true,
                                selected ? 0xB83B82F6 : 0
                        );
                    } catch (Throwable ignored) {
                    }
                    if (tabBg == null) {
                        GradientDrawable bg = new GradientDrawable();
                        bg.setCornerRadius(18f * density);
                        bg.setColor(selected ? 0xFF3B82F6 : 0x26FFFFFF);
                        tabBg = bg;
                    }
                    btn.setBackground(tabBg);
                    btn.setTextColor(selected ? Color.WHITE : 0xE6FFFFFF);
                }
            };

            for (int i = 0; i < snapshot.size(); i++) {
                final int idx = i;
                Button btn = new Button(activity);
                btn.setText(snapshot.get(i).getTabTitle());
                btn.setAllCaps(false);
                btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                btn.setPadding(Math.round(14f * density), Math.round(6f * density),
                        Math.round(14f * density), Math.round(6f * density));
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Math.round(36f * density)
                );
                blp.setMargins(0, 0, Math.round(8f * density), 0);
                btn.setLayoutParams(blp);
                btn.setOnClickListener(v -> {
                    lastSelectedTab = idx;
                    renderCurrentTab[0].run();
                });
                tabButtons[i] = btn;
                tabBar.addView(btn);
            }

            renderCurrentTab[0].run();

            AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(snapshot.size() == 1 ? snapshot.get(0).getTabTitle() + " Controls" : "Universal Patch Controls")
                    .setView(container)
                    .setPositiveButton("Done", null)
                    .create();

            dialog.show();

            Window dialogWindow = dialog.getWindow();
            if (dialogWindow != null) {
                dialogWindow.setDimAmount(0.18f);
                try {
                    View dialogDecor = dialogWindow.getDecorView();
                    if (dialogDecor != null) {
                        dialogDecor.setTag(HUB_VIEW_TAG);
                        Drawable sheetBg = FrostedGlassManager.createHubGlassDrawable(
                                activity,
                                dialogDecor,
                                LiquidGlassDrawable.SurfaceKind.DIALOG_SHEET,
                                26f,
                                false,
                                0
                        );
                        if (sheetBg != null) {
                            dialogWindow.setBackgroundDrawable(sheetBg);
                        }
                    }
                    if (Build.VERSION.SDK_INT >= 31) {
                        dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                        dialogWindow.setBackgroundBlurRadius(56);
                        WindowManager.LayoutParams lp = dialogWindow.getAttributes();
                        lp.setBlurBehindRadius(36);
                        dialogWindow.setAttributes(lp);
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class HubGestureCallback implements Window.Callback {
        private final Window.Callback delegate;
        private final Activity activity;

        HubGestureCallback(Window.Callback delegate, Activity activity) {
            this.delegate = delegate;
            this.activity = activity;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            try {
                if (event != null
                        && event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN
                        && event.getPointerCount() == 3) {
                    showDialog(activity);
                }
            } catch (Throwable ignored) {
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override public boolean dispatchKeyEvent(KeyEvent e) { return delegate.dispatchKeyEvent(e); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent e) { return delegate.dispatchKeyShortcutEvent(e); }
        @Override public boolean dispatchTrackballEvent(MotionEvent e) { return delegate.dispatchTrackballEvent(e); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent e) { return delegate.dispatchGenericMotionEvent(e); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent e) { return delegate.dispatchPopulateAccessibilityEvent(e); }
        @Override public View onCreatePanelView(int f) { return delegate.onCreatePanelView(f); }
        @Override public boolean onCreatePanelMenu(int f, Menu m) { return delegate.onCreatePanelMenu(f, m); }
        @Override public boolean onPreparePanel(int f, View v, Menu m) { return delegate.onPreparePanel(f, v, m); }
        @Override public boolean onMenuOpened(int f, Menu m) { return delegate.onMenuOpened(f, m); }
        @Override public boolean onMenuItemSelected(int f, MenuItem i) { return delegate.onMenuItemSelected(f, i); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams a) { delegate.onWindowAttributesChanged(a); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override
        public void onWindowFocusChanged(boolean h) {
            delegate.onWindowFocusChanged(h);
            try {
                FrostedGlassManager.onWindowFocusChanged(activity);
            } catch (Throwable ignored) {
            }
        }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int f, Menu m) { delegate.onPanelClosed(f, m); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent e) { return delegate.onSearchRequested(e); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback c) { return delegate.onWindowStartingActionMode(c); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback c, int t) { return delegate.onWindowStartingActionMode(c, t); }
        @Override public void onActionModeStarted(ActionMode m) { delegate.onActionModeStarted(m); }
        @Override public void onActionModeFinished(ActionMode m) { delegate.onActionModeFinished(m); }
    }
}
