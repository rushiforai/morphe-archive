package com.waze.gw;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

/** Material 3 basic dialog, built with the same palette and controls as the settings pages. */
final class SettingsDialog {
    private final Activity host;
    private final SettingsTheme theme;
    private final SettingsRows rows;
    private final Dialog dialog;
    private CharSequence title, message, positive, negative;
    private DialogInterface.OnClickListener accept, decline, select;
    private String[] items;
    private int checked;
    private boolean radio;
    private View custom;

    SettingsDialog(Activity host) {
        this(host, new SettingsTheme(host));
    }

    SettingsDialog(Activity host, SettingsTheme theme) {
        this.host = host;
        this.theme = theme;
        rows = new SettingsRows(host, theme);
        dialog = window(host, theme);
    }

    static Dialog window(Activity host, SettingsTheme theme) {
        Dialog d = new Dialog(host, theme.light ? android.R.style.Theme_Material_Light_Dialog_NoActionBar
                                                : android.R.style.Theme_Material_Dialog_NoActionBar);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = d.getWindow();
        window.setBackgroundDrawable(theme.shape(theme.surface, 28, 28));
        window.setDimAmount(.40f);
        window.setGravity(Gravity.CENTER);
        d.setCanceledOnTouchOutside(true);
        return d;
    }

    static void present(Activity host, Dialog d, SettingsTheme theme) {
        if (host.isFinishing() || host.isDestroyed()) return;
        int available = host.getWindow().getDecorView().getWidth();
        if (available <= 0) available = host.getResources().getDisplayMetrics().widthPixels;
        int width = Math.min(theme.dp(400), available - theme.dp(48));
        d.getWindow().setLayout(Math.max(theme.dp(1), width), WRAP_CONTENT);
        d.show();
        // Dismiss with the host even if the user rotates during a download.
        View decor = host.getWindow().getDecorView();
        View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
            public void onViewAttachedToWindow(View v) { }
            public void onViewDetachedFromWindow(View v) { d.dismiss(); }
        };
        decor.addOnAttachStateChangeListener(listener);
        d.setOnDismissListener(ignored -> decor.removeOnAttachStateChangeListener(listener));
    }

    SettingsDialog setTitle(CharSequence text) { title = text; return this; }
    SettingsDialog setMessage(CharSequence text) { message = text; return this; }
    SettingsDialog setView(View view) { custom = view; return this; }
    SettingsDialog setPositiveButton(CharSequence text, DialogInterface.OnClickListener action) {
        positive = text;
        accept = action;
        return this;
    }
    SettingsDialog setNegativeButton(CharSequence text, DialogInterface.OnClickListener action) {
        negative = text;
        decline = action;
        return this;
    }
    SettingsDialog setOnCancelListener(DialogInterface.OnCancelListener listener) {
        dialog.setOnCancelListener(listener);
        return this;
    }
    SettingsDialog setCancelable(boolean cancelable) {
        dialog.setCancelable(cancelable);
        dialog.setCanceledOnTouchOutside(cancelable);
        return this;
    }
    SettingsDialog setItems(String[] labels, DialogInterface.OnClickListener action) {
        items = labels;
        select = action;
        return this;
    }
    SettingsDialog setSingleChoiceItems(String[] labels, int selected, DialogInterface.OnClickListener action) {
        radio = true;
        checked = selected;
        return setItems(labels, action);
    }

    private int dp(int n) { return theme.dp(n); }

    private void bind(View view, DialogInterface.OnClickListener listener, int which) {
        view.setOnClickListener(v -> {
            if (!dialog.isShowing()) return;
            dialog.dismiss();
            if (listener != null) listener.onClick(dialog, which);
        });
    }

    private void addChoice(LinearLayout body, int index) {
        TextView item;
        if (radio) {
            RadioButton button = new RadioButton(host);
            button.setButtonTintList(ColorStateList.valueOf(index == checked ? theme.primary : theme.secondary));
            button.setChecked(index == checked);
            item = button;
        } else {
            item = new TextView(host);
        }
        item.setText(items[index]);
        item.setTextColor(theme.text);
        item.setTextSize(16);
        item.setMinHeight(dp(48));
        item.setPaddingRelative(dp(radio ? 12 : 0), dp(8), 0, dp(8));
        item.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        item.setFocusable(true);
        rows.ripple(item, 0, 12, 12);
        bind(item, select, index);
        body.addView(item, MATCH_PARENT, WRAP_CONTENT);
    }

    private Button action(CharSequence text, DialogInterface.OnClickListener listener, int which) {
        Button button = new Button(dialog.getContext(), null, 0);
        button.setAllCaps(false);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(theme.primary);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(48));
        button.setMinWidth(dp(64));
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        rows.ripple(button, 0, 24, 24);
        bind(button, listener, which);
        return button;
    }

    // Use measured label widths so translated actions and large fonts can stack.
    private final class Actions extends LinearLayout {
        Actions() {
            super(host);
            setGravity(Gravity.END);
            setPadding(dp(12), dp(12), dp(12), dp(16));
            if (negative != null) addView(action(negative, decline, DialogInterface.BUTTON_NEGATIVE));
            if (positive != null) addView(action(positive, accept, DialogInterface.BUTTON_POSITIVE));
        }
        @Override protected void onMeasure(int width, int height) {
            int needed = getPaddingLeft() + getPaddingRight();
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                child.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED);
                needed += child.getMeasuredWidth();
            }
            int orientation = needed > MeasureSpec.getSize(width) ? VERTICAL : HORIZONTAL;
            if (getOrientation() != orientation) setOrientation(orientation);
            super.onMeasure(width, height);
        }
    }

    Dialog show() {
        LinearLayout root = rows.layout(false);
        LinearLayout body = rows.layout(false);
        boolean actions = negative != null || positive != null;
        body.setPadding(dp(24), dp(24), dp(24), actions ? dp(4) : dp(24));
        if (title != null) {
            dialog.setTitle(title);
            TextView headline = rows.label(title, 24, theme.text, false);
            headline.setPadding(0, 0, 0, dp(16));
            if (android.os.Build.VERSION.SDK_INT >= 28) headline.setAccessibilityHeading(true);
            body.addView(headline, MATCH_PARENT, WRAP_CONTENT);
        }
        if (message != null) {
            TextView description = rows.label(message, 14, theme.secondary, false);
            if (items != null || custom != null) description.setPadding(0, 0, 0, dp(12));
            body.addView(description, MATCH_PARENT, WRAP_CONTENT);
        }
        if (custom != null) body.addView(custom, MATCH_PARENT, WRAP_CONTENT);
        if (items != null) for (int i = 0; i < items.length; i++) addChoice(body, i);
        ScrollView scroll = new ScrollView(host);
        scroll.addView(body);
        if (actions) root.addView(new Actions(), MATCH_PARENT, WRAP_CONTENT);
        root.addView(scroll, 0, new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, 1));
        dialog.setContentView(root);
        present(host, dialog, theme);
        return dialog;
    }
}
