package io.github.slyakotdev.extension.cbcgem;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

/**
 * Speed button on the CBC Gem player, next to the Cast button. Not offered on live streams.
 * On Android TV, pressing up opens the menu.
 */
final class PlaybackSpeed {
    private static final float[] SPEEDS = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f};

    /** Kept until the app is closed, so the next episode plays at the same speed. */
    private static float selected = 1f;
    private static float applied = 1f;
    private static boolean controlsVisible;
    private static boolean onTv;
    private static WeakReference<TextView> button = new WeakReference<>(null);
    private static WeakReference<PopupMenu> openMenu = new WeakReference<>(null);

    private PlaybackSpeed() {
    }

    /** Every new player starts at 1x. */
    static void onNewPlayer() {
        applied = 1f;
    }

    static void attach(Activity activity) {
        TextView view = new TextView(activity);
        view.setGravity(Gravity.CENTER);
        view.setTextColor(Color.WHITE);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setOnClickListener(PlaybackSpeed::showMenu);
        view.setVisibility(View.INVISIBLE);
        button = new WeakReference<>(view);
        onTv = "VideoActivityTv".equals(activity.getClass().getSimpleName());
        showSpeed(view);
        if (onTv) {
            placeOnTv(activity, view);
        } else {
            placeOnPhone(activity, view);
        }
    }

    private static void placeOnPhone(Activity activity, TextView view) {
        TypedValue ripple = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
            view.setBackgroundResource(ripple.resourceId);
        }

        // The Cast button is 48dp wide, 8dp from the edge and 4dp from the top.
        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(dp(activity, 56), dp(activity, 48), Gravity.TOP | Gravity.END);
        params.setMargins(0, dp(activity, 4), dp(activity, 60), 0);
        activity.addContentView(view, params);
        view.setOnApplyWindowInsetsListener((v, insets) -> {
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) v.getLayoutParams();
            p.topMargin = dp(activity, 4) + topInset(insets);
            p.rightMargin = dp(activity, 60) + rightInset(insets);
            v.setLayoutParams(p);
            return insets;
        });
        view.requestApplyInsets();
    }

    /**
     * The app keeps the remote on its own controls, so this is a label rather than a button: up opens
     * the menu, unless it moved the remote to another control.
     */
    private static void placeOnTv(Activity activity, TextView view) {
        view.setFocusable(false);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, dp(activity, 40), Gravity.TOP | Gravity.END);
        params.setMargins(0, dp(activity, 30), dp(activity, 52), 0);
        activity.addContentView(view, params);

        onKey(activity, (event, app) -> {
            View controls = activity.getCurrentFocus();
            if (event.getKeyCode() != KeyEvent.KEYCODE_DPAD_UP || event.getAction() != KeyEvent.ACTION_DOWN
                    || event.getRepeatCount() > 0 || controls == null || view.getVisibility() != View.VISIBLE) {
                return app.dispatchKeyEvent(event);
            }
            Rect before = new Rect();
            Rect after = new Rect();
            controls.getFocusedRect(before);
            boolean handled = app.dispatchKeyEvent(event);
            controls.getFocusedRect(after);
            if (!before.equals(after)) {
                return handled;
            }
            PlayerHooks.guard("speed menu", () -> showMenu(view));
            return true;
        });
    }

    private interface KeyHandler {
        boolean onKey(KeyEvent event, Window.Callback app);
    }

    /** Asks the handler about every key before the app's screen gets it. */
    private static void onKey(Activity activity, KeyHandler handler) {
        Window window = activity.getWindow();
        Window.Callback app = window.getCallback();
        window.setCallback((Window.Callback) Proxy.newProxyInstance(PlaybackSpeed.class.getClassLoader(),
                new Class<?>[]{Window.Callback.class}, (proxy, method, args) -> {
                    if ("dispatchKeyEvent".equals(method.getName())) {
                        return handler.onKey((KeyEvent) args[0], app);
                    }
                    try {
                        return method.invoke(app, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }));
    }

    static void setVisible(boolean visible) {
        controlsVisible = visible;
        TextView view = button.get();
        if (view != null) {
            // Called while the controls are being composed, so change the view afterwards.
            view.post(() -> refresh(view));
        }
    }

    /** Re-applies the chosen speed when a new item starts; live streams always play at 1x. */
    static void apply() {
        float wanted = PlayerHooks.live() ? 1f : selected;
        if (wanted != applied) {
            applied = wanted;
            PlayerHooks.speed(wanted);
        }
        TextView view = button.get();
        if (view != null) {
            view.post(() -> refresh(view));
        }
    }

    private static void refresh(TextView view) {
        view.setVisibility(controlsVisible && !PlayerHooks.live() ? View.VISIBLE : View.INVISIBLE);
    }

    private static void showMenu(View anchor) {
        // The app's theme is a light one, which would put a white box over the video.
        PopupMenu menu = new PopupMenu(
                new ContextThemeWrapper(anchor.getContext(), android.R.style.Theme_Material), anchor, Gravity.END);
        for (int i = 0; i < SPEEDS.length; i++) {
            menu.getMenu().add(1, i, i, SPEEDS[i] == 1f ? "Normal" : label(SPEEDS[i]))
                    .setChecked(SPEEDS[i] == selected);
        }
        menu.getMenu().setGroupCheckable(1, true, true);
        menu.setOnMenuItemClickListener(item -> {
            selected = SPEEDS[item.getItemId()];
            PlayerHooks.guard("speed", PlaybackSpeed::apply);
            showSpeed((TextView) anchor);
            return true;
        });
        menu.show();
        openMenu = new WeakReference<>(menu);
    }

    /** An open menu would otherwise cover the floating picture-in-picture window. */
    static void closeMenu() {
        PopupMenu menu = openMenu.get();
        if (menu != null) {
            menu.dismiss();
        }
    }

    private static void showSpeed(TextView view) {
        view.setText(onTv ? "\u25b2  " + label(selected) : label(selected));
        view.setContentDescription("Playback speed " + label(selected));
    }

    private static String label(float speed) {
        String text = speed == (int) speed ? String.valueOf((int) speed) : String.valueOf(speed);
        return text + "x";
    }

    private static int topInset(WindowInsets insets) {
        int inset = insets.getSystemWindowInsetTop();
        if (Build.VERSION.SDK_INT >= 28) {
            DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                inset = Math.max(inset, cutout.getSafeInsetTop());
            }
        }
        return inset;
    }

    private static int rightInset(WindowInsets insets) {
        int inset = insets.getSystemWindowInsetRight();
        if (Build.VERSION.SDK_INT >= 28) {
            DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                inset = Math.max(inset, cutout.getSafeInsetRight());
            }
        }
        return inset;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
