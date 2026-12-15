// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.quotes;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;

import io.github.joancomasfdz.extension.baconreader.ColorPicker;
import io.github.joancomasfdz.extension.baconreader.errors.ErrorDialog;
import io.github.joancomasfdz.extension.baconreader.settings.Settings;

/**
 * "Quote line color": a row that shows the name of the color picked, and opens the colors as circles, as "Account
 * colors" does: the theme's colors first, then Account colors'.
 */
@SuppressWarnings({"unused", "deprecation"})
public class QuoteLineColorPreference extends Preference {
    public QuoteLineColorPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public QuoteLineColorPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public QuoteLineColorPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public QuoteLineColorPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        // Made in code, with no XML to name it.
        setTitle(str("revanced_baconreader_quote_line_color_title"));
        updateSummary();
        setOnPreferenceClickListener(preference -> {
            showDialog();
            return true;
        });
    }

    private void updateSummary() {
        setSummary(ClearerQuotesPatch.name(ClearerQuotesPatch.picked()));
    }

    private void showDialog() {
        try {
            String[] keys = ClearerQuotesPatch.keys();
            int[] colors = new int[keys.length];
            String[] names = new String[keys.length];
            for (int i = 0; i < keys.length; i++) {
                colors[i] = ClearerQuotesPatch.color(i);
                names[i] = ClearerQuotesPatch.name(i);
            }
            ColorPicker.show(getContext(), str("revanced_baconreader_quote_line_color_title"), colors, names,
                    ClearerQuotesPatch.picked(), null, null, index -> {
                        Settings.QUOTE_LINE_COLOR.save(keys[index]);
                        updateSummary();
                    });
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not show the quote line colors", ex);
        }
    }
}
