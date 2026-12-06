/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** A bottom sheet of actions, used for every chat menu so they look and behave the same. */
final class ChatSheet {
    private final Activity activity;
    private final Dialog dialog;
    private final LinearLayout body;

    ChatSheet(Activity activity, String title) {
        this.activity = activity;
        dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, Chat.dp(activity, 8), 0, Chat.dp(activity, 16));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Chat.surface(activity));
        float radius = Chat.dp(activity, 16);
        shape.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
        body.setBackground(shape);
        View handle = new View(activity);
        handle.setBackground(Chat.rounded(activity, Chat.blend(Chat.surface(activity),
                Chat.secondaryText(activity), 0.4f), 2));
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(
                Chat.dp(activity, 32), Chat.dp(activity, 4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = Chat.dp(activity, 8);
        body.addView(handle, handleParams);
        if (title != null) {
            TextView heading = Chat.line(activity, 16, Typeface.BOLD);
            heading.setText(title);
            heading.setPadding(Chat.dp(activity, 20), Chat.dp(activity, 8),
                    Chat.dp(activity, 20), Chat.dp(activity, 8));
            body.addView(heading);
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        dialog.setContentView(scroll);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    ChatSheet item(String icon, String label, Runnable action) {
        return row(icon, label, false, action);
    }

    ChatSheet danger(String icon, String label, Runnable action) {
        return row(icon, label, true, action);
    }

    interface Toggle {
        void changed(boolean checked);
    }

    /** A row with a checkbox that stays open, so several can be ticked in turn. */
    ChatSheet check(String label, boolean checked, Toggle toggle) {
        android.widget.CheckBox box = new android.widget.CheckBox(activity);
        box.setText(label);
        box.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16);
        box.setTextColor(Chat.primaryText(activity));
        box.setButtonTintList(android.content.res.ColorStateList.valueOf(Chat.accent(activity)));
        box.setChecked(checked);
        box.setMinHeight(Chat.dp(activity, 52));
        box.setPaddingRelative(Chat.dp(activity, 16), 0, Chat.dp(activity, 20), 0);
        box.setOnCheckedChangeListener((view, value) -> toggle.changed(value));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(Chat.dp(activity, 12));
        body.addView(box, params);
        return this;
    }

    ChatSheet view(View view) {
        body.addView(view);
        return this;
    }

    void dismiss() {
        dialog.dismiss();
    }

    void show() {
        if (!activity.isFinishing() && !activity.isDestroyed()) dialog.show();
    }

    private ChatSheet row(String icon, String label, boolean danger, Runnable action) {
        int color = danger ? Chat.DANGER : Chat.primaryText(activity);
        TextView row = Chat.line(activity, 16, Typeface.NORMAL);
        row.setText(label);
        row.setTextColor(color);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinHeight(Chat.dp(activity, 52));
        row.setPadding(Chat.dp(activity, 20), 0, Chat.dp(activity, 20), 0);
        row.setCompoundDrawablePadding(Chat.dp(activity, 20));
        Drawable start = icon == null ? null : Chat.drawable(activity, icon, color);
        row.setCompoundDrawablesRelativeWithIntrinsicBounds(start, null, null, null);

        row.setBackground(Chat.themeDrawable(activity, android.R.attr.selectableItemBackground));
        row.setOnClickListener(view -> {
            dialog.dismiss();
            action.run();
        });
        body.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return this;
    }
}
