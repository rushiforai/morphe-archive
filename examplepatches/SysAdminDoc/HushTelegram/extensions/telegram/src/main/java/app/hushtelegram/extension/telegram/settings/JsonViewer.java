/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.Nullable;

import java.util.function.BiFunction;
import java.util.function.Consumer;

import app.hushtelegram.extension.shared.L10n;

/**
 * The View JSON dialog (#144): a search box over the object's JSON, which keeps only the lines
 * holding what's typed, with Share, Copy and Close. Copy leaves the dialog open. When the JSON has
 * hidden key fields, a box under the search shows them, for this dialog only; Copy, Share and the
 * search then use the text with them.
 */
public final class JsonViewer {
    private JsonViewer() {}

    /** The longest text the dialog draws; the copy and the shared file always hold all of it. */
    static final int MAX_SHOWN = 200_000;

    /**
     * Shows [json] over [activity] under [title]. [withKeys] is the same JSON with its key fields
     * written out, or null when nothing was hidden. [filter] keeps the lines of a text that a search
     * matches; [copy] and [share] get the whole text shown, with or without the keys.
     */
    public static AlertDialog show(Activity activity, String title, String json, @Nullable String withKeys,
                                   BiFunction<String, String, String> filter, Consumer<String> copy, Consumer<String> share) {
        Context themed = HushTelegramPreferenceFragment.themed(activity);
        LinearLayout content = new LinearLayout(themed);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(themed, 20);
        content.setPadding(pad, dp(themed, 8), pad, 0);
        String[] whole = {json};

        EditText search = new EditText(themed);
        search.setId(android.R.id.edit);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        search.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        search.setSaveEnabled(false);
        search.setHint(L10n.t("Search"));
        content.addView(search, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        CheckBox keys = null;
        if (withKeys != null && !withKeys.equals(json)) {
            keys = new CheckBox(themed);
            keys.setId(android.R.id.checkbox);
            keys.setText(L10n.t("Show access hashes and file references"));
            keys.setSaveEnabled(false);
            keys.setTextColor(ScreenColors.DEFAULT.title);
            keys.setButtonTintList(ColorStateList.valueOf(ScreenColors.DEFAULT.accent));
            content.addView(keys, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        TextView text = new TextView(themed);
        // Not android.R.id.message: the dialog has its own, empty one, which a lookup by id finds first.
        text.setId(android.R.id.text1);
        text.setTypeface(Typeface.MONOSPACE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        text.setTextIsSelectable(true);
        // JSON reads left to right in every language, and a key never splits at a hyphen.
        text.setTextDirection(View.TEXT_DIRECTION_LTR);
        text.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        text.setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
        text.setText(shown(json));
        // Most of the screen's height, so the search box and the buttons stay in view. Read as it's laid
        // out, since turning or unfolding the phone changes it with the dialog open.
        ScrollView scroll = new ScrollView(themed) {
            @Override protected void onMeasure(int width, int height) {
                int most = (int) (getResources().getDisplayMetrics().heightPixels * 0.6f);
                super.onMeasure(width, MeasureSpec.makeMeasureSpec(most, MeasureSpec.EXACTLY));
            }
        };
        scroll.setId(android.R.id.list);
        scroll.setScrollbarFadingEnabled(false);
        scroll.addView(text, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        Runnable refresh = () -> {
            String kept = filter.apply(whole[0], search.getText().toString());
            text.setText(kept.isEmpty() ? L10n.t("No lines match.") : shown(kept));
            scroll.scrollTo(0, 0);
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable typed) {
                refresh.run();
            }
        });
        if (keys != null) {
            keys.setOnCheckedChangeListener((box, checked) -> {
                whole[0] = checked ? withKeys : json;
                refresh.run();
            });
        }

        AlertDialog dialog = new AlertDialog.Builder(themed)
                .setTitle(title)
                .setView(content)
                .setPositiveButton(L10n.t("Share"), (shownDialog, which) -> share.accept(whole[0]))
                .setNeutralButton(L10n.t("Copy"), null)
                .setNegativeButton(L10n.t("Close"), null)
                .show();
        ScreenColors.dialog(dialog);
        // Copy keeps the dialog open, so a search can go on after it.
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(clicked -> copy.accept(whole[0]));
        // The keyboard makes room rather than covering the buttons.
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        return dialog;
    }

    /** At most {@link #MAX_SHOWN} characters of [json], cut at a line's end with a note. */
    static String shown(String json) {
        if (json.length() <= MAX_SHOWN) return json;
        int cut = json.lastIndexOf('\n', MAX_SHOWN);
        return json.substring(0, cut > 0 ? cut : MAX_SHOWN) + "\n...";
    }

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }
}
