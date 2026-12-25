package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shared Waze-native UI styling helpers (dark/light aware, rounded chips, readable dialogs).
 * Keeps every injected card, pill and dialog aligned with Waze's own visual language.
 */
final class DriveUi {
    static final int WAZE_BLUE = 0xFF0099FF;
    static final int WAZE_BLUE_NIGHT = 0xFF33CCFF;

    private DriveUi() {
    }

    static boolean isNight(Context c) {
        if (c == null) return true;
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    static int dialogTheme(Context c) {
        return isNight(c) ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    static int accent(Context c) {
        return accent(isNight(c));
    }

    static int accent(boolean night) {
        return night ? WAZE_BLUE_NIGHT : WAZE_BLUE;
    }

    static int textPrimary(Context c) {
        return textPrimary(isNight(c));
    }

    static int textPrimary(boolean night) {
        return night ? 0xFFF2F4F8 : 0xFF1A1C1E;
    }

    static int textMuted(Context c) {
        return textMuted(isNight(c));
    }

    static int textMuted(boolean night) {
        return night ? 0xFFAEB4BE : 0xFF5F6368;
    }

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    /** Creates a native-looking rounded pill chip (used in route cards and ETA drawer). */
    static TextView chip(Context c, String label, int bgColor, int textColor) {
        TextView tv = new TextView(c);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTextColor(textColor);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setSingleLine(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(c, 12));
        bg.setColor(bgColor);
        tv.setBackground(bg);
        int h = dp(c, 8), v = dp(c, 3);
        tv.setPadding(h, v, h, v);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        return tv;
    }

    /** Wraps an EditText with clean Waze-style padding and rounded outline inside an AlertDialog. */
    static LinearLayout wrapInput(Activity a, EditText input) {
        return wrapInput(a, input, isNight(a));
    }

    static LinearLayout wrapInput(Activity a, EditText input, boolean night) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, 20), dp(a, 10), dp(a, 20), dp(a, 4));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(a, 12));
        bg.setColor(night ? 0xFF252830 : 0xFFF1F3F6);
        bg.setStroke(dp(a, 1), night ? 0xFF3E4452 : 0xFFD0D5DD);
        input.setBackground(bg);
        input.setTextColor(textPrimary(night));
        input.setHintTextColor(textMuted(night));
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        int p = dp(a, 12);
        input.setPadding(p, dp(a, 10), p, dp(a, 10));
        box.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return box;
    }

    /** Ensures dialog action buttons are always high-contrast in both dark and light themes. */
    static void styleDialog(Context c, AlertDialog dlg) {
        styleDialog(c, dlg, isNight(c));
    }

    static void styleDialog(Context c, AlertDialog dlg, boolean night) {
        if (dlg == null) return;
        Button pos = dlg.getButton(DialogInterface.BUTTON_POSITIVE);
        if (pos != null) {
            pos.setTextColor(night ? WAZE_BLUE_NIGHT : WAZE_BLUE);
            pos.setTypeface(Typeface.DEFAULT_BOLD);
        }
        Button neg = dlg.getButton(DialogInterface.BUTTON_NEGATIVE);
        if (neg != null) neg.setTextColor(night ? 0xFFB0BEC5 : 0xFF5F6368);
        Button neu = dlg.getButton(DialogInterface.BUTTON_NEUTRAL);
        if (neu != null) neu.setTextColor(night ? 0xFF80CBC4 : 0xFF00796B);
    }

    static int pillBg(Context c) {
        return isNight(c) ? 0xEE1A1D24 : 0xF4FFFFFF;
    }

    static int pillStroke(Context c) {
        return isNight(c) ? 0x33FFFFFF : 0x1F000000;
    }

    static int cardSurface(Context c) {
        return cardSurface(isNight(c));
    }

    static int cardSurface(boolean night) {
        return night ? 0xFF22262E : 0xFFF2F5F8;
    }
}
