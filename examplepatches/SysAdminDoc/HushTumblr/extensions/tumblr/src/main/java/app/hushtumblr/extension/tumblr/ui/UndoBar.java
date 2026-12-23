/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.tumblr.settings.HushTumblrPreferenceFragment;
import app.hushtumblr.extension.tumblr.settings.ScreenColors;
import app.hushtumblr.extension.tumblr.settings.SpokenLine;

/** A line at the bottom of Tumblr's screen saying what just changed, with an Undo that leaves on its own. */
public final class UndoBar extends LinearLayout {
    static final String BAR = "undo_bar", LINE = "undo_bar_line", UNDO = "undo_bar_undo";
    private static WeakReference<UndoBar> showing = new WeakReference<>(null);

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Button undo;
    private final SpokenLine line;
    private final Runnable expire = this::expire;

    /** Shows [message] over the screen [context] belongs to, in place of the last one. Without a screen it's a toast. */
    public static void show(Context context, String message, Runnable undo) {
        Activity activity = activity(context);
        ViewGroup screen = activity == null || activity.isFinishing() || activity.isDestroyed()
                ? null : activity.findViewById(android.R.id.content);
        if (screen == null) {
            Utils.showToastShort(message);
            return;
        }
        UndoBar last = showing.get();
        if (last != null) last.leave();
        Context themed = HushTumblrPreferenceFragment.themed(context);
        UndoBar bar = new UndoBar(themed, undo);
        int gap = dp(themed, 12);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        place.setMargins(gap, gap, gap, gap * 2);
        screen.addView(bar, place);
        showing = new WeakReference<>(bar);
        bar.line.say(message);
        bar.wait(themed);
    }

    private UndoBar(Context context, Runnable action) {
        super(context);
        setTag(BAR);
        setOrientation(VERTICAL);
        setLayoutDirection(context.getResources().getConfiguration().getLayoutDirection());
        int padding = dp(context, 12);
        setPadding(padding, padding, padding, padding);
        GradientDrawable background = new GradientDrawable();
        background.setColor(ScreenColors.DEFAULT.card);
        background.setCornerRadius(dp(context, 12));
        background.setStroke(dp(context, 1), ScreenColors.DEFAULT.outline);
        setBackground(background);
        setElevation(dp(context, 8));
        // A touch between the words and the button stays off the post underneath.
        setClickable(true);
        setFocusable(false);
        TextView label = new TextView(context);
        label.setTag(LINE);
        label.setTextSize(14);
        label.setTextColor(ScreenColors.DEFAULT.title);
        label.setPaddingRelative(0, dp(context, 8), 0, dp(context, 12));
        line = new SpokenLine(label);
        addView(label);
        undo = new Button(context);
        undo.setTag(UNDO);
        undo.setText(L10n.t("Undo"));
        ScreenColors.DEFAULT.secondaryAction(undo);
        undo.setOnClickListener(ignored -> {
            if (getParent() == null) return;
            leave();
            action.run();
        });
        LayoutParams end = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        end.gravity = Gravity.END;
        addView(undo, end);
    }

    private void wait(Context context) {
        AccessibilityManager reader = context.getSystemService(AccessibilityManager.class);
        int time = 10000;
        if (reader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) time = reader.getRecommendedTimeoutMillis(time,
                AccessibilityManager.FLAG_CONTENT_TEXT | AccessibilityManager.FLAG_CONTENT_CONTROLS);
        else if (reader != null && reader.isTouchExplorationEnabled()) time = 60000;
        handler.removeCallbacks(expire);
        handler.postDelayed(expire, time);
    }

    /** Never goes away under someone on its Undo with a keyboard or a screen reader. */
    private void expire() {
        boolean onUndo = undo.isAttachedToWindow() && (undo.isFocused() && !undo.isInTouchMode()
                || undo.createAccessibilityNodeInfo().isAccessibilityFocused());
        if (onUndo) wait(getContext());
        else leave();
    }

    private void leave() {
        handler.removeCallbacks(expire);
        line.cancel();
        if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).removeView(this);
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(expire);
        line.cancel();
    }

    private static Activity activity(Context context) {
        for (int i = 0; i < 16 && context != null; i++) {
            if (context instanceof Activity) return (Activity) context;
            if (!(context instanceof ContextWrapper)) return null;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
