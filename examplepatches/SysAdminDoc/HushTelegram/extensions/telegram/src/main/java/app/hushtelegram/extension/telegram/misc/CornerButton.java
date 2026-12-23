/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.ui.Dim;

/**
 * A button at the bottom right of one of Telegram's screens, above the navigation bar. What it's for
 * updates it as the screen draws.
 */
@SuppressLint("ViewConstructor")
abstract class CornerButton extends TextView implements View.OnAttachStateChangeListener {
    // White reads on each of these at 4.5 to 1 or better.
    private static final int IDLE_LIGHT = 0xFF1F74CC;
    private static final int IDLE_DARK = 0xFF2F6EA5;
    private static final int BUSY_LIGHT = 0xFF5B6B7C;
    private static final int BUSY_DARK = 0xFF4A5A68;

    /**
     * A listener of its own. TextView is one already, and its onPreDraw scrolls a centered
     * single-line label into view, so taking that method over leaves the button blank (#163).
     */
    private final ViewTreeObserver.OnPreDrawListener follow = () -> {
        update();
        return true;
    };
    private final GradientDrawable shape = new GradientDrawable();
    private int color;

    CornerButton(Context context, String tag, String text, String description) {
        super(context);
        setTag(tag);
        setText(text);
        setContentDescription(description);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setGravity(Gravity.CENTER);
        setSingleLine(true);
        setTextColor(Color.WHITE);
        setMinHeight(Dim.dp(40));
        setPadding(Dim.dp(18), Dim.dp(10), Dim.dp(18), Dim.dp(10));
        shape.setCornerRadius(Dim.dp(20));
        setBackground(shape);
        setElevation(Dim.dp(4));
        setClickable(true);
        setFocusable(true);
        addOnAttachStateChangeListener(this);
    }

    /** Asked before each frame. Shows or hides the button and calls {@link #paint} while it shows. */
    abstract void update();

    /** Adds the button to [frame], a screen's own view. */
    void into(FrameLayout frame) {
        frame.addView(this, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END));
    }

    @Override public void onViewAttachedToWindow(View view) {
        getViewTreeObserver().addOnPreDrawListener(follow);
    }

    @Override public void onViewDetachedFromWindow(View view) {
        getViewTreeObserver().removeOnPreDrawListener(follow);
    }

    void visible(boolean show) {
        int visibility = show ? VISIBLE : GONE;
        if (getVisibility() != visibility) setVisibility(visibility);
    }

    /** Its color, gray while [busy], and its place on the screen. */
    void paint(boolean busy) {
        boolean dark = Utils.isDarkModeEnabled();
        int now = busy ? (dark ? BUSY_DARK : BUSY_LIGHT) : (dark ? IDLE_DARK : IDLE_LIGHT);
        if (color != now) {
            color = now;
            shape.setColor(now);
        }
        position();
    }

    /** 16 dp in from the screen's corner, and above the navigation bar where the screen reaches under it. */
    private void position() {
        ViewGroup.LayoutParams params = getLayoutParams();
        if (!(params instanceof FrameLayout.LayoutParams)) return;
        FrameLayout.LayoutParams frame = (FrameLayout.LayoutParams) params;
        int margin = Dim.dp(16);
        int bottom = margin + underNavigation();
        if (frame.bottomMargin == bottom && frame.getMarginEnd() == margin && frame.rightMargin == margin) return;
        frame.bottomMargin = bottom;
        frame.rightMargin = margin;
        frame.setMarginEnd(margin);
        setLayoutParams(frame);
    }

    /** How far the screen's view reaches under the navigation bar. */
    private int underNavigation() {
        View parent = (View) getParent();
        if (parent == null) return 0;
        WindowInsets insets = parent.getRootWindowInsets();
        if (insets == null) return 0;
        int[] at = new int[2];
        parent.getLocationInWindow(at);
        int windowHeight = parent.getRootView().getHeight();
        @SuppressWarnings("deprecation") int navigation = insets.getSystemWindowInsetBottom();
        return Math.max(0, at[1] + parent.getHeight() - (windowHeight - navigation));
    }
}
