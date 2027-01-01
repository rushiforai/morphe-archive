package app.laftel.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.method.LinkMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.laftel.extension.shared.Utils;

/** A card with a title, scrolling text and buttons, in the style of the patch settings' popups. */
final class NoticePopup {

    private static final int PURPLE = 0xFF816BFF;

    private final Activity activity;
    private final boolean dark;
    private final float density;
    private final Typeface regular;
    private final Typeface bold;
    private final LinearLayout panel;
    /** The row {@link #button} fills. */
    private LinearLayout buttons;
    final Dialog dialog;

    NoticePopup(Activity activity, String titleText, String subtitleText, CharSequence bodyText) {
        this.activity = activity;
        dark = PatchSettingsScreen.isDarkTheme(activity);
        density = activity.getResources().getDisplayMetrics().density;
        regular = PatchSettingsScreen.font(activity, "pretendard_regular", Typeface.NORMAL);
        bold = PatchSettingsScreen.font(activity, "pretendard_bold", Typeface.BOLD);
        dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);

        panel = new LinearLayout(activity) {
            @Override
            protected void onConfigurationChanged(Configuration changed) {
                super.onConfigurationChanged(changed);
                // The app's activity is not created again when its window gets narrower (split screen, foldable).
                fitWidth(dp(changed.screenWidthDp));
            }
        };
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(24), dp(20), dp(20));
        panel.setBackground(rounded(dark ? 0xFF1E1E1E : 0xFFFFFFFF, 24));

        TextView title = text(titleText, 20, dark ? 0xFFF7F7F7 : 0xFF121212, bold);
        title.setGravity(Gravity.CENTER);
        title.setMaxLines(3);
        panel.addView(title, row(0));
        if (subtitleText != null) {
            TextView subtitle = text(subtitleText, 14, dark ? 0xFFABABAB : 0xFF8A8A8A, regular);
            subtitle.setGravity(Gravity.CENTER);
            panel.addView(subtitle, row(6));
        }

        TextView body = text(bodyText, 14, dark ? 0xFFE2E2E2 : 0xFF505050, regular);
        body.setLineSpacing(0, 1.3f);
        body.setPadding(dp(16), dp(16), dp(16), dp(16));
        body.setLinkTextColor(PURPLE);
        body.setHighlightColor(Color.TRANSPARENT);
        body.setMovementMethod(LinkMovementMethod.getInstance());
        ScrollView scroller = new ScrollView(activity);
        scroller.setBackground(rounded(dark ? 0xFF2A2A2A : 0xFFF2F2F2, 16));
        scroller.setClipToOutline(true);
        scroller.addView(body);
        // Gives way when the screen is too low for everything: the buttons stay.
        LinearLayout.LayoutParams scrollerParams = row(20);
        scrollerParams.weight = 1f;
        panel.addView(scroller, scrollerParams);
    }

    /** Starts a new row of buttons. */
    NoticePopup buttonRow() {
        buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        panel.addView(buttons, row(12));
        return this;
    }

    /** A button in the current row. It closes the popup after its action. */
    NoticePopup button(String label, boolean primary, Runnable action) {
        int background = primary ? (dark ? 0xFFFFFFFF : 0xFF121212) : dark ? 0xFF2E2E2E : 0xFFEDEDED;
        int color = primary ? (dark ? 0xFF121212 : 0xFFFFFFFF) : dark ? 0xFFF7F7F7 : 0xFF121212;
        TextView button = text(label, 16, color, regular);
        button.setGravity(Gravity.CENTER);
        // Two lines with a large font on a narrow screen.
        button.setMaxLines(2);
        button.setMinHeight(dp(52));
        button.setPadding(dp(8), 0, dp(8), 0);
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(primary == dark ? 0x1A000000 : 0x33FFFFFF), rounded(background, 26), null));
        button.setOnClickListener(v -> {
            try {
                if (action != null) action.run();
            } catch (Throwable ex) {
                Utils.logException("Notice popup: " + label + " failure", ex);
            }
            dismiss();
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        if (buttons.getChildCount() > 0) params.leftMargin = dp(12);
        buttons.addView(button, params);
        return this;
    }

    void show() {
        dialog.setContentView(panel);
        // Only the buttons and the back key close it, not a tap beside it.
        dialog.setCanceledOnTouchOutside(false);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        fitWidth(activity.getResources().getDisplayMetrics().widthPixels);
        dialog.show();
    }

    private void fitWidth(int available) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(Math.min(available - dp(32), dp(480)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    void dismiss() {
        try {
            if (dialog.isShowing()) dialog.dismiss();
        } catch (Throwable ex) {
            Utils.logException("Notice popup: close failure", ex);
        }
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private LinearLayout.LayoutParams row(int topMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topMargin);
        return params;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private TextView text(CharSequence value, float size, int color, Typeface typeface) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(color);
        view.setTypeface(typeface);
        return view;
    }
}
