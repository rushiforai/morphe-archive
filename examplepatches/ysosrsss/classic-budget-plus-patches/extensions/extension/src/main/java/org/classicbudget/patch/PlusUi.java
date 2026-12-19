package org.classicbudget.patch;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shared building blocks of the Plus screens, so they read as one app: the YNAB title bar, cards with rows
 * ("title, subtitle, ›") instead of stacks of grey buttons, small group labels, label … value lines and
 * one filled main button. Only layout: every screen keeps its texts, actions and content descriptions.
 */
final class PlusUi {
    /** The title bar colour of the original app's screens. */
    static final int BAR = 0xFF12414F;

    private PlusUi() { }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Page colour of the gray dark style; cards sit one step lighter (AddonTheme.cardSurface). */
    static final int GRAY_PAGE = 0xFF1E1E1E;

    /**
     * Teal bar with the app icon like the original screens (orange stays on the TEST edition), and one page
     * colour for every Plus screen: some get it from the Material theme (#303030), others from Android's
     * force dark (black), so the gray style sets it here. Black (OLED) keeps the black window.
     */
    static void bar(Activity activity) {
        try {
            android.app.ActionBar bar = activity.getActionBar();
            if (bar != null) {
                bar.setBackgroundDrawable(new ColorDrawable(BAR));
                android.content.pm.ApplicationInfo app = activity.getApplicationInfo();
                android.graphics.drawable.Drawable logo = activity.getDrawable(app.logo != 0 ? app.logo : app.icon);
                // The Material bar puts the title right against the icon; keep the gap the original screens have.
                if (logo != null) bar.setIcon(new android.graphics.drawable.InsetDrawable(logo, 0, 0, dp(activity, 8), 0));
                bar.setDisplayShowHomeEnabled(true);
            }
            if (AddonTheme.dark(activity) && !AddonTheme.black(activity))
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(GRAY_PAGE));
        } catch (RuntimeException unexpected) {
            // Never break a screen for a colour.
        }
        PlusEdition.mark(activity);
    }

    static int secondary(Context context) {
        return AddonTheme.dark(context) ? 0xFFA6AEB2 : 0xFF6E7579;
    }

    private static int divider(Context context) {
        return AddonTheme.dark(context) ? 0xFF2E3336 : 0xFFECEFF1;
    }

    /** A rounded card; rows added with {@link #row} get a thin line between them. */
    static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AddonTheme.cardSurface(context));
        return card;
    }

    static LinearLayout.LayoutParams cardParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(context, 10);
        return params;
    }

    /** Small grey label above a group of cards ("Your profiles"). */
    static TextView groupLabel(Context context, String text) {
        TextView label = new TextView(context);
        label.setText(text.toUpperCase(java.util.Locale.getDefault()));
        label.setTextSize(12);
        label.setLetterSpacing(0.06f);
        label.setTextColor(secondary(context));
        label.setPadding(dp(context, 4), dp(context, 14), dp(context, 4), dp(context, 6));
        return label;
    }

    static void line(LinearLayout card) {
        if (card.getChildCount() == 0) return;
        View line = new View(card.getContext());
        line.setBackgroundColor(divider(card.getContext()));
        card.addView(line, new LinearLayout.LayoutParams(-1, Math.max(1, dp(card.getContext(), 1) / 2 + 1)));
    }

    /** "Title / subtitle ›" row, optionally with a small status pill; the content description stays the screen's own. */
    static LinearLayout row(LinearLayout card, String title, String subtitle, String pill, int pillKind, String description, Runnable action) {
        Context context = card.getContext();
        line(card);
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 52));
        row.setPadding(dp(context, 14), dp(context, 10), dp(context, 10), dp(context, 10));
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(context);
        t.setText(title);
        t.setTextSize(15.5f);
        t.setTextColor(AddonTheme.titleColor(context));
        texts.addView(t);
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            TextView s = new TextView(context);
            s.setText(subtitle.trim());
            s.setTextSize(12.5f);
            s.setTextColor(secondary(context));
            texts.addView(s);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        if (pill != null && !pill.isEmpty()) row.addView(pill(context, pill, pillKind));
        if (action != null) {
            TextView chevron = new TextView(context);
            chevron.setText("›");
            chevron.setTextSize(20);
            chevron.setTextColor(secondary(context));
            chevron.setPadding(dp(context, 8), 0, dp(context, 2), 0);
            row.addView(chevron);
            row.setClickable(true);
            row.setFocusable(true);
            android.util.TypedValue selectable = new android.util.TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, selectable, true)) {
                // Ripple over the row; the card's own surface stays behind it (foreground needs Android 6).
                if (android.os.Build.VERSION.SDK_INT >= 23) row.setForeground(context.getDrawable(selectable.resourceId));
                else row.setBackgroundResource(selectable.resourceId);
            }
            row.setOnClickListener(v -> action.run());
        }
        row.setContentDescription(description != null ? description : title);
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    static final int PILL_OK = 0, PILL_OFF = 1, PILL_WARN = 2;

    static TextView pill(Context context, String text, int kind) {
        boolean dark = AddonTheme.dark(context);
        TextView p = new TextView(context);
        p.setText(text);
        p.setTextSize(11.5f);
        p.setSingleLine(true);
        p.setPadding(dp(context, 8), dp(context, 2), dp(context, 8), dp(context, 2));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 10));
        int fill, color;
        if (kind == PILL_OK) { fill = dark ? 0xFF16403C : 0xFFE3F1EF; color = AddonTheme.actionColor(context); }
        else if (kind == PILL_WARN) { fill = dark ? 0xFF4A3410 : 0xFFFFF1DC; color = dark ? 0xFFFFC266 : 0xFFA35B00; }
        else { fill = dark ? 0xFF2E3336 : 0xFFEEEEEE; color = secondary(context); }
        bg.setColor(fill);
        p.setBackground(bg);
        p.setTextColor(color);
        return p;
    }

    /** "Label ........ value" line inside a card. */
    static LinearLayout keyValue(Context context, String label, CharSequence value) {
        LinearLayout r = new LinearLayout(context);
        r.setPadding(dp(context, 14), dp(context, 4), dp(context, 14), dp(context, 4));
        TextView k = new TextView(context);
        k.setText(label);
        k.setTextSize(13.5f);
        k.setTextColor(secondary(context));
        r.addView(k, new LinearLayout.LayoutParams(0, -2, 1));
        TextView v = new TextView(context);
        v.setText(value);
        v.setTextSize(14);
        v.setTextColor(AddonTheme.titleColor(context));
        v.setGravity(Gravity.END);
        v.setTextIsSelectable(true);
        r.addView(v, new LinearLayout.LayoutParams(-2, -2));
        return r;
    }

    /** Card heading: bold title and a grey line below (no action). */
    static LinearLayout heading(Context context, String title, String subtitle) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 6));
        TextView t = new TextView(context);
        t.setText(title);
        t.setTextSize(16);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(AddonTheme.titleColor(context));
        box.addView(t);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView s = new TextView(context);
            s.setText(subtitle);
            s.setTextSize(12.5f);
            s.setTextColor(secondary(context));
            box.addView(s);
        }
        return box;
    }

    /** Small grey text, for explanations inside a card or a page. */
    static TextView small(Context context, String text) {
        TextView t = new TextView(context);
        t.setText(text);
        t.setTextSize(12.5f);
        t.setTextColor(secondary(context));
        t.setPadding(dp(context, 14), dp(context, 4), dp(context, 14), dp(context, 8));
        return t;
    }

    /** Full-width button: filled for the main action, outlined for the others. */
    static Button button(Context context, String label, boolean main, Runnable action) {
        Button b = new Button(context, null, android.R.attr.borderlessButtonStyle);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextSize(15);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 10));
        if (main) {
            bg.setColor(AddonTheme.dark(context) ? 0xFF2D6E7E : BAR);
            b.setTextColor(0xFFFFFFFF);
        } else {
            bg.setColor(0x00000000);
            bg.setStroke(dp(context, 1), AddonTheme.dark(context) ? 0xFF4F6B68 : 0xFFC9D6D4);
            b.setTextColor(AddonTheme.actionColor(context));
        }
        b.setBackground(bg);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    /**
     * The Plus look for a button made elsewhere (a plain Android button looked grey and boxy next to Plus cards):
     * filled for the main action, outlined for the others, dimmed when disabled. Sizes and layout stay the caller's.
     */
    static Button style(Button b, boolean main) {
        Context c = b.getContext();
        boolean dark = AddonTheme.dark(c);
        int inset = dp(c, 4);
        GradientDrawable on = new GradientDrawable(), off = new GradientDrawable();
        on.setCornerRadius(dp(c, 10));
        off.setCornerRadius(dp(c, 10));
        if (main) {
            on.setColor(dark ? 0xFF2D6E7E : BAR);
            off.setColor(dark ? 0xFF33413F : 0xFFDCE3E2);
        } else {
            on.setColor(0x00000000);
            on.setStroke(dp(c, 1), dark ? 0xFF4F6B68 : 0xFFC9D6D4);
            off.setColor(0x00000000);
            off.setStroke(dp(c, 1), dark ? 0xFF3A4745 : 0xFFE3E8E7);
        }
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled}, new android.graphics.drawable.InsetDrawable(off, 0, inset, 0, inset));
        states.addState(new int[]{}, new android.graphics.drawable.InsetDrawable(on, 0, inset, 0, inset));
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x22000000), states, null));
        b.setTextColor(new android.content.res.ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}},
            new int[]{secondary(c), main ? 0xFFFFFFFF : AddonTheme.actionColor(c)}));
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        b.setPadding(dp(c, 16), dp(c, 12), dp(c, 16), dp(c, 12));
        return b;
    }

    static LinearLayout.LayoutParams buttonParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(context, 48));
        params.topMargin = dp(context, 8);
        return params;
    }
}
