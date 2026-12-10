/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import app.zaxor.extension.zalo.call.CodecSupport;
import app.zaxor.extension.zalo.call.RecordingCodecs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * "Audio format" of call recordings: AAC or Opus, then a bitrate of that codec. Tapping a codec saves
 * it at once (with the bitrate it had before); tapping a bitrate saves both and closes the dialog.
 */
final class AudioFormatDialog {
    private AudioFormatDialog() { }

    /** Settings row note, e.g. "Opus · 16 kbps · .ogg"; {@code warning[0]} is set when Opus is chosen but unavailable. */
    static String summary(Context context, boolean vietnamese, boolean[] warning) {
        String stored = CodecSupport.storedAudioCodec(context);
        if (RecordingCodecs.OPUS.equals(stored) && !CodecSupport.canEncodeOpus()) {
            warning[0] = true;
            return vietnamese ? "Opus · máy không hỗ trợ, dùng AAC" : "Opus · not supported on this phone, using AAC";
        }
        warning[0] = false;
        return RecordingCodecs.audioLabel(stored) + " · " + CodecSupport.audioKbps(context, stored) + " kbps · ."
            + RecordingCodecs.audioExtension(stored);
    }

    static void show(Context context, boolean dark, boolean vietnamese, Runnable onChanged) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(context, 20), 0, dp(context, 12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(dp(context, 12));
        box.setBackground(background);

        TextView heading = ZaloUi.text(context, vietnamese ? "Định dạng âm thanh" : "Audio format", dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
        box.addView(heading, matchWrap());

        boolean opusAvailable = CodecSupport.canEncodeOpus();
        String[] codec = { CodecSupport.effectiveAudioCodec(context) };
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        TextView note = ZaloUi.text(context, "", dark);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setPadding(dp(context, 20), dp(context, 4), dp(context, 20), dp(context, 4));
        Runnable[] rebuild = { null };
        rebuild[0] = () -> {
            fillNote(context, note, dark, vietnamese, codec[0], opusAvailable);
            fillBitrates(context, list, dark, vietnamese, codec[0], () -> {
                dialog.dismiss();
                if (onChanged != null) onChanged.run();
            });
        };

        CodecChoice.create(context, dark,
            new String[] { "AAC", "Opus" },
            new String[] { vietnamese ? "Phát được ở mọi nơi" : "Plays everywhere",
                vietnamese ? "Tệp nhỏ hơn" : "Smaller files" },
            new boolean[] { true, opusAvailable },
            RecordingCodecs.OPUS.equals(codec[0]) ? 1 : 0,
            index -> {
                codec[0] = index == 1 ? RecordingCodecs.OPUS : RecordingCodecs.AAC;
                ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.CALL_RECORDING_AUDIO_CODEC, codec[0]).apply();
                rebuild[0].run();
                if (onChanged != null) onChanged.run();
            }, box);
        box.addView(note, matchWrap());
        box.addView(list, matchWrap());
        rebuild[0].run();

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(context, 48), dp(context, 320));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static void fillNote(Context context, TextView note, boolean dark, boolean vietnamese, String codec,
            boolean opusAvailable) {
        StringBuilder text = new StringBuilder();
        if (RecordingCodecs.OPUS.equals(codec)) {
            text.append(vietnamese ? "Lưu tệp .ogg. Người nhận trên Zalo có thể phải tải về mới nghe được."
                : "Saved as .ogg. On Zalo the recipient may need to download it before playing.");
        } else {
            text.append(vietnamese ? "Lưu tệp .m4a." : "Saved as .m4a.");
            if (CodecSupport.audioKbps(context, RecordingCodecs.AAC) == RecordingCodecs.AAC_DEFAULT_KBPS) {
                text.append(vietnamese ? " AAC 64 kbps giữ như cũ: bản ghi âm thanh nổi dùng 96 kbps."
                    : " AAC 64 kbps works as before: stereo recordings use 96 kbps.");
            }
        }
        note.setTextColor(ZaloUi.secondaryText(dark));
        if (!opusAvailable) {
            String warning = vietnamese ? "Máy này không mã hoá được Opus (cần Android 10 trở lên)."
                : "This phone cannot encode Opus (needs Android 10 or later).";
            android.text.SpannableString spanned = new android.text.SpannableString(text + "\n" + warning);
            spanned.setSpan(new android.text.style.ForegroundColorSpan(CodecChoice.WARNING), text.length() + 1,
                spanned.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            note.setText(spanned);
        } else {
            note.setText(text);
        }
    }

    /** Radio rows of the bitrates of {@code codec}; a tap saves codec and bitrate and runs {@code onPicked}. */
    private static void fillBitrates(Context context, LinearLayout list, boolean dark, boolean vietnamese, String codec,
            Runnable onPicked) {
        list.removeAllViews();
        int accent = ZaloUi.accentColor(dark);
        int selected = CodecSupport.audioKbps(context, codec);
        int fallback = RecordingCodecs.defaultAudioKbps(codec);
        String key = RecordingCodecs.OPUS.equals(codec) ? ZaxorPrefs.CALL_RECORDING_OPUS_KBPS : ZaxorPrefs.CALL_RECORDING_AAC_KBPS;
        for (int kbps : RecordingCodecs.audioPresets(codec)) {
            final int choice = kbps;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(context, 48));
            row.setPadding(dp(context, 14), dp(context, 2), dp(context, 20), dp(context, 2));
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                row.setBackgroundResource(ripple.resourceId);
            }
            RadioButton radio = new RadioButton(context);
            radio.setClickable(false);
            radio.setFocusable(false);
            radio.setChecked(kbps == selected);
            radio.setButtonTintList(new ColorStateList(
                new int[][] { { android.R.attr.state_checked }, { } },
                new int[] { accent, ZaloUi.secondaryText(dark) }));
            row.addView(radio, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout texts = new LinearLayout(context);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView title = ZaloUi.text(context, kbps + " kbps"
                + (kbps == fallback ? (vietnamese ? " · Mặc định" : " · Default") : ""), dark);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            if (kbps == selected) {
                title.setTextColor(accent);
                title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
            }
            texts.addView(title, matchWrap());
            TextView size = ZaloUi.text(context, RecordingCodecs.mbPerMinute(kbps, vietnamese), dark);
            size.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            size.setTextColor(ZaloUi.secondaryText(dark));
            texts.addView(size, matchWrap());
            LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            textsParams.leftMargin = dp(context, 6);
            row.addView(texts, textsParams);
            row.setOnClickListener(view -> {
                ZaxorPrefs.of(context).edit()
                    .putString(ZaxorPrefs.CALL_RECORDING_AUDIO_CODEC, codec)
                    .putInt(key, choice)
                    .apply();
                onPicked.run();
            });
            list.addView(row, matchWrap());
        }
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
