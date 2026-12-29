package app.morphe.extension.swiftkey;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shared dark/light-aware button and surface helpers so mod screens
 * (Layout Studio, Theme Studio, Mod Settings, GigaAM Settings) share
 * one consistent rounded pill style instead of legacy system Buttons.
 */
public final class ModUiStyle {
    private ModUiStyle() {}

    public static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    public static int accentColor(Context context) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.colorAccent, tv, true)) {
            int color = tv.resourceId != 0
                    ? context.getResources().getColor(tv.resourceId, context.getTheme())
                    : tv.data;
            if (color != 0) return color;
        }
        return Color.parseColor("#4F7DF3");
    }

    public static int primaryTextColor(Context context) {
        return isDark(context) ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
    }

    public static int secondaryBgColor(Context context) {
        return isDark(context) ? Color.parseColor("#2B2D36") : Color.parseColor("#E9ECEF");
    }

    public static int strokeColor(Context context) {
        return isDark(context) ? Color.parseColor("#3E4352") : Color.parseColor("#CBD5E1");
    }

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable roundedRect(int fill, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) d.setStroke(strokeWidthPx, strokeColor);
        return d;
    }

    public static void stylePillButton(
            Button button,
            int fill,
            int stroke,
            int textColor,
            float radiusPx,
            int strokeWidthPx
    ) {
        button.setAllCaps(false);
        button.setSingleLine(false);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(textColor);
        button.setBackground(roundedRect(fill, radiusPx, strokeWidthPx, stroke));
        button.setStateListAnimator(null);
    }

    public static void styleSecondaryButton(Button button, Context context, int radiusDp, ModUiIcons.Icon icon) {
        styleSecondaryButton(button, context, radiusDp);
        ModUiIcons.attachButtonIcon(button, context, icon, 18, primaryTextColor(context));
    }

    public static void styleSecondaryButton(Button button, Context context, int radiusDp) {
        stylePillButton(
                button,
                secondaryBgColor(context),
                strokeColor(context),
                primaryTextColor(context),
                dp(context, radiusDp),
                dp(context, 1)
        );
    }

    public static int onColor(int bgColor) {
        double r = Color.red(bgColor) / 255.0;
        double g = Color.green(bgColor) / 255.0;
        double b = Color.blue(bgColor) / 255.0;
        double luma = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return luma > 0.62 ? Color.parseColor("#0F172A") : Color.WHITE;
    }

    public static void stylePrimaryButton(Button button, Context context, int radiusDp, ModUiIcons.Icon icon) {
        int fg = onColor(accentColor(context));
        stylePrimaryButton(button, context, radiusDp);
        ModUiIcons.attachButtonIcon(button, context, icon, 18, fg);
    }

    public static void stylePrimaryButton(Button button, Context context, int radiusDp) {
        int accent = accentColor(context);
        stylePillButton(
                button,
                accent,
                accent,
                onColor(accent),
                dp(context, radiusDp),
                0
        );
    }

    public static void styleDangerButton(Button button, Context context, int radiusDp, ModUiIcons.Icon icon) {
        boolean dark = isDark(context);
        styleDangerButton(button, context, radiusDp);
        ModUiIcons.attachButtonIcon(button, context, icon, 18,
                dark ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"));
    }

    public static void styleDangerButton(Button button, Context context, int radiusDp) {
        boolean dark = isDark(context);
        stylePillButton(
                button,
                dark ? Color.parseColor("#3B1D26") : Color.parseColor("#FEE2E2"),
                dark ? Color.parseColor("#991B1B") : Color.parseColor("#FCA5A5"),
                dark ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"),
                dp(context, radiusDp),
                dp(context, 1)
        );
    }

    public static LinearLayout.LayoutParams fullWidthButtonParams(Context context, int topDp, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 48));
        lp.setMargins(dp(context, 16), dp(context, topDp), dp(context, 16), dp(context, bottomDp));
        return lp;
    }

    public static int pageBgColor(Context context) {
        return isDark(context) ? Color.parseColor("#121418") : Color.parseColor("#F8FAFC");
    }

    public static int cardBgColor(Context context) {
        return isDark(context) ? Color.parseColor("#1F222A") : Color.parseColor("#FFFFFF");
    }

    /** Creates a Material 3-style rounded surface card with 1dp border and consistent padding. */
    public static LinearLayout card(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundedRect(cardBgColor(context), dp(context, 14), dp(context, 1), strokeColor(context)));
        box.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));
        return box;
    }

    public static int secondaryTextColor(Context context) {
        return isDark(context) ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
    }

    public static final int BADGE_NEUTRAL = 0;
    public static final int BADGE_OK = 1;
    public static final int BADGE_WARN = 2;

    public static void styleBadge(TextView badgeView, Context context, int tone) {
        boolean dark = isDark(context);
        int bg;
        int fg;
        if (tone == BADGE_OK) {
            bg = dark ? Color.parseColor("#16362B") : Color.parseColor("#DCFCE7");
            fg = dark ? Color.parseColor("#6EE7B7") : Color.parseColor("#166534");
        } else if (tone == BADGE_WARN) {
            bg = dark ? Color.parseColor("#3A2D16") : Color.parseColor("#FEF3C7");
            fg = dark ? Color.parseColor("#FDE68A") : Color.parseColor("#92400E");
        } else {
            bg = dark ? Color.parseColor("#2A2D37") : Color.parseColor("#E2E8F0");
            fg = dark ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569");
        }
        badgeView.setTextColor(fg);
        badgeView.setBackground(roundedRect(bg, dp(context, 8), 0, 0));
    }

    /** Consistent clickable navigation card (title + subtitle + right chevron) for Mod Settings. */
    public static LinearLayout navCard(Context context, String title, String summary, Runnable onClick) {
        return navCard(context, null, title, summary, null, BADGE_NEUTRAL, null, onClick);
    }

    public static LinearLayout navCard(Context context, ModUiIcons.Icon icon, String title, String summary, Runnable onClick) {
        return navCard(context, icon, title, summary, null, BADGE_NEUTRAL, null, onClick);
    }

    /** Navigation card with an optional right-side status pill badge (and optional ref to update it live). */
    public static LinearLayout navCard(
            Context context,
            String title,
            String summary,
            String badgeText,
            int badgeTone,
            TextView[] badgeOut,
            Runnable onClick
    ) {
        return navCard(context, null, title, summary, badgeText, badgeTone, badgeOut, onClick);
    }

    /** Navigation card with a leading tinted icon badge and an optional right-side status pill badge. */
    public static LinearLayout navCard(
            Context context,
            ModUiIcons.Icon icon,
            String title,
            String summary,
            String badgeText,
            int badgeTone,
            TextView[] badgeOut,
            Runnable onClick
    ) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(context, 14), dp(context, 13), dp(context, 14), dp(context, 13));
        card.setBackground(roundedRect(cardBgColor(context), dp(context, 12), dp(context, 1), strokeColor(context)));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> onClick.run());

        if (icon != null) {
            android.view.View iconBadge = ModUiIcons.badge(context, icon, accentColor(context));
            int size = dp(context, 36);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(size, size);
            ilp.setMarginEnd(dp(context, 12));
            card.addView(iconBadge, ilp);
        }

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText(title);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setTextColor(primaryTextColor(context));
        textCol.addView(titleTv);

        if (summary != null && !summary.isEmpty()) {
            TextView sumTv = new TextView(context);
            sumTv.setText(summary);
            sumTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            sumTv.setTextColor(secondaryTextColor(context));
            sumTv.setPadding(0, dp(context, 3), 0, 0);
            textCol.addView(sumTv);
        }

        card.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (badgeText != null || badgeOut != null) {
            TextView badgeTv = new TextView(context);
            badgeTv.setSingleLine(true);
            badgeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            badgeTv.setTypeface(Typeface.DEFAULT_BOLD);
            badgeTv.setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4));
            styleBadge(badgeTv, context, badgeTone);
            if (badgeText != null && !badgeText.isEmpty()) {
                badgeTv.setText(badgeText);
                badgeTv.setVisibility(android.view.View.VISIBLE);
            } else {
                badgeTv.setVisibility(android.view.View.GONE);
            }
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.setMarginStart(dp(context, 8));
            card.addView(badgeTv, blp);
            if (badgeOut != null && badgeOut.length > 0) {
                badgeOut[0] = badgeTv;
            }
        }

        TextView chevron = new TextView(context);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setTextColor(secondaryTextColor(context));
        chevron.setPadding(dp(context, 8), 0, dp(context, 2), 0);
        card.addView(chevron);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(context, 16), dp(context, 4), dp(context, 16), dp(context, 4));
        card.setLayoutParams(lp);
        return card;
    }

    /** Compact amber warning card listing active conflicts with native SwiftKey settings. */
    public static LinearLayout warningBanner(Context context, java.util.List<String> messages) {
        boolean dark = isDark(context);
        int bg = dark ? 0xFF2B2314 : 0xFFFFF8E1;
        int stroke = dark ? 0xFF6B4F1D : 0xFFFFD54F;
        int titleColor = dark ? 0xFFFFD54F : 0xFF8D5B00;
        int bodyColor = dark ? 0xFFF3E5C0 : 0xFF5D4000;

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundedRect(bg, dp(context, 12), dp(context, 1), stroke));
        box.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));

        TextView title = new TextView(context);
        title.setText("⚠ " + I18n.tr(
                "Конфликт с настройками SwiftKey",
                "Conflict with SwiftKey settings",
                "Conflicto con los ajustes de SwiftKey"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(titleColor);
        box.addView(title);

        if (messages != null) {
            for (String msg : messages) {
                TextView line = new TextView(context);
                line.setText("• " + msg);
                line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                line.setTextColor(bodyColor);
                line.setPadding(0, dp(context, 4), 0, 0);
                box.addView(line);
            }
        }
        return box;
    }
}
