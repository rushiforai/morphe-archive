/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.zaxor.aurora.AuroraI18n;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/** Offline phrase lookup. Unknown text is never replaced with an approximation. */
final class LocketCaptionPhrases {
    private static final Pattern SPACES = Pattern.compile("[\\p{Z}\\s]+");
    private static final Map<String, String> TRANSLATIONS = new HashMap<>();
    static {
        // The historical feature ideas and phrases at 9a12e064 were reviewed. These pairs are
        // symmetric and the lookup requires a complete phrase instead of a substring.
        pair("Good morning", "Chào buổi sáng");
        pair("Good night", "Chúc ngủ ngon");
        pair("Coffee time", "Giờ uống cà phê");
        pair("Miss you", "Nhớ bạn");
        pair("On my way", "Mình đang trên đường tới");
        pair("Study time", "Đến giờ học rồi");
        pair("Coffee run", "Đi cà phê");
        pair("I'm so hungry", "Đói quá");
        pair("Let's go out", "Đi chơi thôi");
        pair("Just got home", "Vừa về tới nhà");
        pair("See you soon", "Hẹn gặp lại sớm");
        pair("Happy birthday", "Chúc mừng sinh nhật");
        pair("Have a nice day", "Chúc bạn một ngày vui");
        pair("I made this", "Mình làm cái này");
        pair("A little break", "Nghỉ một chút");
        pair("It's raining", "Trời đang mưa");
        pair("Sunny today", "Hôm nay trời nắng");
        pair("Look at the sky", "Nhìn bầu trời kìa");
        pair("Dinner time", "Đến giờ ăn tối");
        pair("Good luck", "Chúc may mắn");
        pair("Thank you", "Cảm ơn bạn");
        pair("Take care", "Giữ gìn sức khỏe nhé");
        pair("Sleep well", "Ngủ ngon");
        pair("Heading out", "Mình đi đây");
    }

    private LocketCaptionPhrases() { }

    private static String normalize(String input) {
        return SPACES.matcher(Normalizer.normalize(input, Normalizer.Form.NFC)).replaceAll(" ")
                .trim().toLowerCase(Locale.ROOT);
    }

    private static void pair(String english, String vietnamese) {
        TRANSLATIONS.put(normalize(english), vietnamese);
        TRANSLATIONS.put(normalize(vietnamese), english);
    }

    static String translate(String input) {
        if (input == null || input.length() > 160) return null;
        String phrase = normalize(input);
        int end = phrase.length();
        while (end > 0 && ".!?…".indexOf(phrase.charAt(end - 1)) >= 0) end--;
        String match = TRANSLATIONS.get(phrase.substring(0, end).trim());
        return match == null ? null : match + phrase.substring(end);
    }

    private static boolean enabled() { return LocketSettings.isActive(LocketPatchFeature.CAPTION_PHRASES); }

    static void show(Activity activity, String initial, Consumer<String> apply) {
        if (!enabled() || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * activity.getResources().getDisplayMetrics().density);
        form.setPadding(pad, 0, pad, 0);
        EditText input = new EditText(activity);
        input.setSaveEnabled(false);
        input.setMaxLines(3);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(160)});
        input.setHint(AuroraI18n.localize("Write a caption", "Nhập chú thích"));
        input.setText(initial);
        TextView preview = new TextView(activity);
        preview.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        form.addView(input);
        form.addView(preview);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(LocketPatchFeature.CAPTION_PHRASES.getTitle()).setView(form)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(AuroraI18n.localize("Translate", "Dịch"), null)
                .setPositiveButton(apply == null ? AuroraI18n.localize("Copy", "Sao chép")
                        : AuroraI18n.localize("Apply", "Áp dụng"), null).show();
        Runnable update = () -> {
            String value = enabled() ? translate(input.getText().toString()) : null;
            preview.setText(value != null ? value : AuroraI18n.localize("No matching phrase", "Không tìm thấy cụm từ khớp"));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(value != null);
        };
        input.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                preview.setText("");
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            }
            public void afterTextChanged(android.text.Editable s) { }
        });
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> update.run());
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = enabled() ? translate(input.getText().toString()) : null;
            if (value == null) { update.run(); return; }
            if (apply != null) apply.accept(value);
            else {
                ClipboardManager clipboard = activity.getSystemService(ClipboardManager.class);
                if (clipboard == null) return;
                clipboard.setPrimaryClip(ClipData.newPlainText("caption", value));
            }
            dialog.dismiss();
        });
        if (initial == null || initial.isEmpty()) dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        else update.run();
    }
}
