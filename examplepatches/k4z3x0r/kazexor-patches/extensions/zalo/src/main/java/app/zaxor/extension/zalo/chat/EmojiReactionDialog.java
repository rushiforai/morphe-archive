/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Compact categorized Unicode emoji picker dialog for custom message reactions, including a
 * per-device JSON-backed Recents bar and validated free-form Unicode emoji input.
 */
public final class EmojiReactionDialog {
    private static final int MAX_RECENTS = 12;
    private static final int MAX_EMOJI_UTF16 = 16;

    public interface Callback {
        void onEmojiPicked(String emoji);
    }

    private static final String[] CURATED_EMOJIS = {
        "🔥", "💀", "😭", "🤣", "🥹", "😍", "🤩", "😎", "🥳", "🤯", "🫡", "🫶",
        "❤️", "💔", "💯", "✨", "⚡", "🎉", "🎊", "🏆", "👑", "💎", "🌹", "🍀",
        "👍", "👎", "👏", "🙌", "🤝", "🙏", "💪", "✌️", "👌", "👀", "🧠", "🫂",
        "😂", "😊", "😇", "😉", "😏", "😒", "🙄", "😬", "😱", "😡", "🤬", "🤡",
        "👻", "👽", "🤖", "🐱", "🐶", "🦊", "🐼", "🐸", "🦄", "🦋", "🐉", "🦖",
        "☕", "🧋", "🍺", "🍕", "🍜", "🎂", "🍓", "🍉", "🚀", "🚗", "✈️", "🎵"
    };

    private EmojiReactionDialog() { }

    /** Pure helper to record a newly used emoji at the front of the bounded JSON recents array. */
    public static String prependRecent(String existingStored, String emoji) {
        String clean = sanitizeSingleEmoji(emoji);
        if (clean.isEmpty()) return existingStored == null ? "" : existingStored;
        List<String> list = parseRecents(existingStored);
        list.remove(clean);
        list.add(0, clean);
        while (list.size() > MAX_RECENTS) list.remove(list.size() - 1);
        return SimpleJson.stringify(list);
    }

    /** Parses JSON-array recents (with graceful fallback for legacy comma-separated lists). */
    public static List<String> parseRecents(String stored) {
        List<String> out = new ArrayList<>();
        if (stored == null) return out;
        String trimmed = stored.trim();
        if (trimmed.isEmpty()) return out;
        if (trimmed.startsWith("[")) {
            try {
                List<Object> arr = SimpleJson.parseArray(trimmed);
                for (Object elem : arr) {
                    if (!(elem instanceof String)) continue;
                    String clean = sanitizeSingleEmoji((String) elem);
                    if (!clean.isEmpty() && !out.contains(clean)) {
                        out.add(clean);
                        if (out.size() >= MAX_RECENTS) break;
                    }
                }
                return out;
            } catch (SimpleJson.ParseException ignored) {
                return out;
            }
        }
        for (String part : trimmed.split(",")) {
            String clean = sanitizeSingleEmoji(part);
            if (!clean.isEmpty() && !out.contains(clean)) {
                out.add(clean);
                if (out.size() >= MAX_RECENTS) break;
            }
        }
        return out;
    }

    /**
     * Validates and bounds a single Unicode emoji cluster (<= 16 UTF-16 units), rejecting plain
     * ASCII text, commas, Bidi/format overrides, and dangling ZWJ sequences.
     */
    public static String sanitizeSingleEmoji(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        boolean hasEmojiSymbol = false;
        int i = 0;
        while (i < trimmed.length()) {
            int cp = trimmed.codePointAt(i);
            int charCount = Character.charCount(cp);
            i += charCount;
            if (Character.isISOControl(cp) || Character.isWhitespace(cp)) break;
            if (cp == ',' || isDisallowedFormatOrBidi(cp)) return "";
            if ((cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z')) return "";
            if (sb.length() + charCount > MAX_EMOJI_UTF16) break;
            sb.appendCodePoint(cp);
            if (Character.getType(cp) == Character.OTHER_SYMBOL || cp == 0x20E3) {
                hasEmojiSymbol = true;
            }
        }
        while (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\u200D') {
            sb.setLength(sb.length() - 1);
        }
        return hasEmojiSymbol ? sb.toString() : "";
    }

    private static boolean isDisallowedFormatOrBidi(int cp) {
        if (cp == 0x200D || cp == 0xFE0F || cp == 0xFE0E) return false; // ZWJ & variation selectors
        if (cp == 0x061C || cp == 0xFEFF) return true;
        if (cp >= 0x200B && cp <= 0x200F) return true;
        if (cp == 0x2028 || cp == 0x2029) return true;
        if (cp >= 0x202A && cp <= 0x202E) return true;
        if (cp >= 0x2060 && cp <= 0x206F) return true;
        // Allow tag sequences U+E0020..U+E007F only inside regional subdivision flags? Reject control/tag spam.
        return cp >= 0xE0000 && cp <= 0xE007F;
    }

    public static void show(Context context, boolean darkMode, boolean vietnamese, Callback callback) {
        if (context == null || callback == null) return;
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(context, 14);
        root.setPadding(pad, ZaloUi.px(context, 10), pad, pad);

        LinearLayout inputRow = new LinearLayout(context);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText customInput = new EditText(context);
        customInput.setSingleLine(true);
        customInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(MAX_EMOJI_UTF16) });
        customInput.setHint(vietnamese ? "Hoặc nhập emoji bất kỳ..." : "Or type any emoji...");
        customInput.setTextColor(ZaloUi.primaryText(context, darkMode));
        customInput.setHintTextColor(ZaloUi.secondaryText(darkMode));
        inputRow.addView(customInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView sendBtn = new TextView(context);
        sendBtn.setText(vietnamese ? "Thả" : "Send");
        sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sendBtn.setTypeface(Typeface.DEFAULT_BOLD);
        sendBtn.setTextColor(0xFFFFFFFF);
        GradientDrawable sendBg = new GradientDrawable();
        sendBg.setCornerRadius(ZaloUi.px(context, 14));
        sendBg.setColor(0xFF0068FF);
        sendBtn.setBackground(sendBg);
        sendBtn.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 8), ZaloUi.px(context, 14), ZaloUi.px(context, 8));
        inputRow.addView(sendBtn);
        root.addView(inputRow);

        ScrollView scroll = new ScrollView(context);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 310));
        scrollLp.topMargin = ZaloUi.px(context, 8);
        root.addView(scroll, scrollLp);

        int dialogTheme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        AlertDialog dialog = new AlertDialog.Builder(context, dialogTheme)
            .setTitle(vietnamese ? "Chọn emoji bất kỳ" : "Pick any emoji")
            .setView(root)
            .setNegativeButton(vietnamese ? "Đóng" : "Close", null)
            .create();

        Callback dispatch = chosen -> {
            String clean = sanitizeSingleEmoji(chosen);
            if (clean.isEmpty()) {
                Toast.makeText(context, vietnamese ? "Hãy nhập 1 emoji hợp lệ" : "Enter a valid emoji",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            String prev = ZaxorPrefs.of(context).getString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, "");
            ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, prependRecent(prev, clean)).apply();
            dialog.dismiss();
            callback.onEmojiPicked(clean);
        };

        sendBtn.setOnClickListener(v -> dispatch.onEmojiPicked(
            customInput.getText() == null ? "" : customInput.getText().toString()));

        List<String> recents = parseRecents(ZaxorPrefs.of(context).getString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, ""));
        if (!recents.isEmpty()) {
            addSection(content, context, darkMode, vietnamese ? "Gần đây" : "Recent", recents, dispatch);
        }
        addSection(content, context, darkMode, vietnamese ? "Phổ biến" : "Popular",
            Arrays.asList(CURATED_EMOJIS), dispatch);

        dialog.show();
    }

    private static void addSection(LinearLayout parent, Context context, boolean darkMode,
            String title, List<String> emojis, Callback onPick) {
        TextView hdr = new TextView(context);
        hdr.setText(title);
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(ZaloUi.secondaryText(darkMode));
        hdr.setPadding(ZaloUi.px(context, 4), ZaloUi.px(context, 8), 0, ZaloUi.px(context, 4));
        parent.addView(hdr);

        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(6);
        int cellSize = ZaloUi.px(context, 44);
        for (String emoji : emojis) {
            TextView cell = new TextView(context);
            cell.setText(emoji);
            cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            cell.setGravity(Gravity.CENTER);
            cell.setOnClickListener(v -> onPick.onEmojiPicked(emoji));
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = cellSize;
            glp.height = cellSize;
            grid.addView(cell, glp);
        }
        parent.addView(grid);
    }
}
