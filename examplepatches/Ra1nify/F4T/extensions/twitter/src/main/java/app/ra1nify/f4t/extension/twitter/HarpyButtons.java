package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shared Harpy button and surface factories aligned with rby_button tokens:
 * 12dp radius, zero elevation, secondary@10% ripple (onPrimary@24% for elevated).
 */
final class HarpyButtons {

    private HarpyButtons() {
    }

    static int dp(Context context, float value) {
        return HarpySpacing.dp(context, value);
    }

    /** Creates a rounded 12dp drawable with RippleDrawable press feedback. */
    static Drawable rippleSurface(Context context, HarpyTheme theme, int bgColor,
                                  int strokeColor, int strokePx, int radiusDp,
                                  int rippleColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bgColor);
        shape.setCornerRadius(dp(context, radiusDp));
        if (strokePx > 0) {
            shape.setStroke(strokePx, strokeColor);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(context, radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), shape, mask);
    }

    static Drawable cardRipple(Context context, HarpyTheme theme) {
        return rippleSurface(context, theme, theme.card, 0, 0, 12,
                HarpyTheme.withAlpha(theme.secondary, 0x1A));
    }

    static Drawable transparentRipple(Context context, HarpyTheme theme, int radiusDp) {
        return rippleSurface(context, theme, Color.TRANSPARENT, 0, 0, radiusDp,
                HarpyTheme.withAlpha(theme.secondary, 0x1A));
    }

    /** Text button (transparent background, primary label). */
    static TextView text(Context context, HarpyTheme theme, CharSequence label,
                         int textColor, View.OnClickListener onClick) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(15);
        btn.setTypeface(Fonts.comfortaa(context, false));
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10));
        btn.setBackground(transparentRipple(context, theme, 12));
        btn.setClickable(true);
        btn.setFocusable(true);
        if (onClick != null) btn.setOnClickListener(onClick);
        return btn;
    }

    /** Elevated primary button (primary background, onPrimary label, onPrimary@24% ripple). */
    static TextView elevated(Context context, HarpyTheme theme, CharSequence label,
                             View.OnClickListener onClick) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(15);
        btn.setTypeface(Fonts.comfortaa(context, true));
        btn.setTextColor(theme.onPrimary);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(context, 18), dp(context, 10), dp(context, 18), dp(context, 10));
        btn.setBackground(rippleSurface(context, theme, theme.primary, 0, 0, 12,
                HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        btn.setClickable(true);
        btn.setFocusable(true);
        if (onClick != null) btn.setOnClickListener(onClick);
        return btn;
    }

    /** Outlined button (transparent background, 1dp primary@80% border). */
    static TextView outlined(Context context, HarpyTheme theme, CharSequence label,
                             int tintColor, View.OnClickListener onClick) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(15);
        btn.setTypeface(Fonts.comfortaa(context, false));
        btn.setTextColor(tintColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10));
        btn.setBackground(rippleSurface(context, theme, Color.TRANSPARENT,
                HarpyTheme.withAlpha(tintColor, 0xCC), Math.max(1, dp(context, 1)), 12,
                HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        btn.setClickable(true);
        btn.setFocusable(true);
        if (onClick != null) btn.setOnClickListener(onClick);
        return btn;
    }

    /** Card row with optional leading icon, label, and 12dp card ripple. */
    static LinearLayout cardRow(Context context, HarpyTheme theme, HarpyIcons.Icon iconKind,
                                CharSequence label, int fgColor, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        row.setBackground(cardRipple(context, theme));
        row.setClickable(true);
        row.setFocusable(true);
        if (iconKind != null) {
            ImageView iv = HarpyIcons.create(context, iconKind, dp(context, 20), fgColor);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    dp(context, 20), dp(context, 20));
            ilp.rightMargin = dp(context, 12);
            row.addView(iv, ilp);
        }
        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setTextSize(15);
        tv.setTypeface(Fonts.comfortaa(context, false));
        tv.setTextColor(fgColor);
        row.addView(tv, new LinearLayout.LayoutParams(0, -2, 1f));
        if (onClick != null) row.setOnClickListener(onClick);
        return row;
    }

    /** Sets enabled state along with consistent disabled opacity. */
    static void setEnabled(View view, boolean enabled) {
        if (view == null) return;
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : 0.42f);
    }
}
