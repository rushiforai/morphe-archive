/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.preference.Preference;
import android.text.InputType;
import android.text.format.Formatter;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import java.util.Arrays;

import app.hushpinterest.extension.pinterest.ads.SeenPins;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;

/**
 * Seen pins to remember (#54): how many pins Hide pins you've already seen keeps before the oldest
 * go. A list of counts, unlimited, and a number typed in.
 */
@SuppressWarnings("deprecation") // Framework preferences are what the shared settings page builds on.
public final class SeenPinsLimitPreference extends Preference {
    /** The number box on screen, for tests. */
    @Nullable static AlertDialog typing;

    SeenPinsLimitPreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        setKey("action_seen_pins_limit");
        setPersistent(false);
        setTitle(L10n.t(context, "Seen pins to remember"));
        setOnPreferenceClickListener(preference -> {
            tapped();
            return true;
        });
    }

    @Override public CharSequence getSummary() {
        return summary(getContext());
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new SettingsRows.RowSemantics(this, Button.class));
    }

    /** The mark Arabic digits are grouped with. */
    private static final char ARABIC_THOUSANDS = 0x066C;

    /** What the row says: the limit and what it costs on the phone. Saved, so a pause doesn't change it. */
    static String summary(Context context) {
        int limit = SeenPins.limitOf(SeenPins.KEEP.savedValue());
        if (limit == Integer.MAX_VALUE) {
            return L10n.f("No limit, up to about 2 billion pins. Each takes %1$d bytes on the phone, so a million "
                    + "take about %2$s.", SeenPins.BYTES_PER_PIN, size(context, 1_000_000));
        }
        return L10n.f("Up to %1$s pins, about %2$s on the phone. Past that, the oldest you've seen go first.",
                count(limit), size(context, limit));
    }

    static String count(long value) {
        return String.format(L10n.locale(), "%,d", value);
    }

    private static String size(Context context, long pins) {
        return Formatter.formatShortFileSize(L10n.localized(context), pins * SeenPins.BYTES_PER_PIN);
    }

    /** What the list shows for [limit], one of {@link SeenPins#LIMITS}. */
    static String label(String limit) {
        return SeenPins.UNLIMITED.equals(limit) ? L10n.t("Unlimited") : count(SeenPins.limitOf(limit));
    }

    private void tapped() {
        String[] limits = SeenPins.LIMITS;
        CharSequence[] names = new CharSequence[limits.length + 1];
        for (int index = 0; index < limits.length; index++) names[index] = label(limits[index]);
        names[limits.length] = L10n.t("Type a number");
        int limit = SeenPins.limitOf(SeenPins.KEEP.savedValue());
        String saved = limit == Integer.MAX_VALUE ? SeenPins.UNLIMITED : String.valueOf(limit);
        int checked = Arrays.asList(limits).indexOf(saved);
        if (checked < 0) checked = limits.length;
        AlertDialog dialog = HushDialogs.builder(getContext())
                .setTitle(getTitle())
                .setSingleChoiceItems(names, checked, (shown, which) -> {
                    shown.dismiss();
                    if (which < limits.length) choose(limits[which]);
                    else type();
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .create();
        HushDialogs.prepareChoices(dialog);
        dialog.show();
        HushDialogs.paint(dialog);
    }

    /** A box for a number of the person's own. */
    void type() {
        Context context = HushPinterestPreferenceFragment.themed(getContext());
        EditText field = new EditText(context);
        field.setId(android.R.id.edit);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setSingleLine(true);
        int limit = SeenPins.limitOf(SeenPins.KEEP.savedValue());
        if (limit != Integer.MAX_VALUE) {
            field.setText(String.valueOf(limit));
            field.setSelection(field.getText().length());
        }
        FrameLayout holder = new FrameLayout(context);
        int side = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, ScreenColors.SIDE_DP,
                context.getResources().getDisplayMetrics()));
        holder.setPaddingRelative(side, side / 2, side, 0);
        holder.addView(field, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT));
        try {
            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle(getTitle())
                    .setMessage(L10n.f("Type a number from %1$s to %2$s.", count(SeenPins.MIN_LIMIT),
                            count(SeenPins.MAX_LIMIT)))
                    .setView(holder)
                    .setPositiveButton(L10n.t("Save"), (shown, which) -> typed(String.valueOf(field.getText())))
                    .setNegativeButton(L10n.t("Cancel"), null)
                    .create();
            dialog.setOnDismissListener(gone -> {
                if (typing == gone) typing = null;
            });
            dialog.create();
            ScreenColors.dialog(dialog);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            typing = dialog;
        } catch (RuntimeException failure) {
            Logger.printInfo(() -> "Could not show the seen pins number box: " + failure.getClass().getSimpleName());
            Utils.showToastLong(L10n.t("Couldn't open the number box. Try again."));
        }
    }

    /** Saves [text] when it's a number in range, and says so when it isn't. */
    void typed(String text) {
        long value = number(text);
        if (value < SeenPins.MIN_LIMIT || value > SeenPins.MAX_LIMIT) {
            Utils.showToastLong(L10n.f("Type a number from %1$s to %2$s.", count(SeenPins.MIN_LIMIT),
                    count(SeenPins.MAX_LIMIT)));
            return;
        }
        choose(String.valueOf(value));
    }

    /** [text] as a whole number in any script's digits, with spaces and the separators a keyboard may add left out, or -1. */
    static long number(String text) {
        if (text == null) return -1;
        long value = 0;
        boolean any = false;
        for (int at = 0; at < text.length(); at++) {
            char letter = text.charAt(at);
            int digit = Character.digit(letter, 10);
            if (digit >= 0) {
                value = value * 10 + digit;
                any = true;
                if (value > SeenPins.MAX_LIMIT) return Long.MAX_VALUE;
            } else if (",.'".indexOf(letter) < 0 && letter != ARABIC_THOUSANDS && !Character.isWhitespace(letter)) {
                return -1;
            }
        }
        return any ? value : -1;
    }

    void choose(String limit) {
        SeenPins.keep(limit);
        notifyChanged();
    }
}
