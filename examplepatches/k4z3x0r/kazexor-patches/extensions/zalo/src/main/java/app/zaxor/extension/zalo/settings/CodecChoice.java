/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.zaxor.extension.zalo.ui.ZaloUi;

/** Two side-by-side codec cards for the recording dialogs: a title and a short hint each; one is selected. */
final class CodecChoice {
    private CodecChoice() { }

    /** Warning text colour of notes (matches the amber of the recording progress popup). */
    static final int WARNING = 0xFFD98A00;

    interface Listener {
        void onChosen(int index);
    }

    private final LinearLayout[] cards = new LinearLayout[2];
    private final TextView[] titles = new TextView[2];
    private final boolean[] enabled = { true, true };
    private Context context;
    private boolean dark;

    /**
     * Builds the cards into {@code parent}; {@code available[i]} false shows card i dimmed and not tappable.
     * {@code listener} gets the index of every tap on an enabled card.
     */
    static CodecChoice create(Context context, boolean dark, String[] titles, String[] hints, boolean[] available,
            int selected, Listener listener, LinearLayout parent) {
        CodecChoice choice = new CodecChoice();
        choice.context = context;
        choice.dark = dark;
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(dp(context, 20), dp(context, 4), dp(context, 20), dp(context, 4));
        for (int index = 0; index < 2; index++) {
            final int which = index;
            choice.enabled[index] = available[index];
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(context, 8), dp(context, 8), dp(context, 8), dp(context, 8));
            TextView title = ZaloUi.text(context, titles[index], dark);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            title.setGravity(Gravity.CENTER);
            card.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView hint = ZaloUi.text(context, hints[index], dark);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            hint.setTextColor(ZaloUi.secondaryText(dark));
            hint.setGravity(Gravity.CENTER);
            card.addView(hint, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
            if (!available[index]) card.setAlpha(0.4f);
            card.setOnClickListener(view -> {
                if (!choice.enabled[which]) return;
                choice.select(which);
                if (listener != null) listener.onChosen(which);
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            if (index == 0) params.rightMargin = dp(context, 6);
            else params.leftMargin = dp(context, 6);
            bar.addView(card, params);
            choice.cards[index] = card;
            choice.titles[index] = title;
        }
        choice.select(selected);
        parent.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        return choice;
    }

    /** Draws card {@code selected} as chosen (accent outline and bold title). */
    void select(int selected) {
        int accent = ZaloUi.accentColor(dark);
        for (int index = 0; index < 2; index++) {
            boolean on = index == selected;
            GradientDrawable background = new GradientDrawable();
            background.setCornerRadius(dp(context, 10));
            background.setColor(on ? (accent & 0x00FFFFFF) | 0x1F000000 : 0x00000000);
            background.setStroke(dp(context, on ? 2 : 1), on ? accent : ZaloUi.divider(context, dark));
            cards[index].setBackground(background);
            titles[index].setTextColor(on ? accent : ZaloUi.primaryText(context, dark));
            titles[index].setTypeface(Typeface.create(titles[index].getTypeface(), on ? Typeface.BOLD : Typeface.NORMAL));
        }
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
