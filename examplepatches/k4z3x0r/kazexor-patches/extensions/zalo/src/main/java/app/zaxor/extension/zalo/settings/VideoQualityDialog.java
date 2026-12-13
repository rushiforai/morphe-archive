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
import android.widget.ScrollView;
import android.widget.TextView;

import app.zaxor.extension.zalo.call.CodecSupport;
import app.zaxor.extension.zalo.call.RecordingCodecs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * "Video quality" of call recording: H.264 or H.265, then three level radios. Tapping a codec saves it
 * at once; tapping a level saves it and closes the dialog.
 */
final class VideoQualityDialog {
    private VideoQualityDialog() { }

    static final int DEFAULT = 1;

    /** Short name of a level, for the settings row note. */
    static String label(int level, boolean vietnamese) {
        switch (level) {
            case 0: return vietnamese ? "Thấp (480p)" : "Low (480p)";
            case 2: return vietnamese ? "Cao (720p · 30fps)" : "High (720p · 30fps)";
            case 3: return "Full HD (1080p · 30fps)";
            case 4: return "Full HD (1080p · 60fps)";
            case 5: return "2K QHD (1440p · 60fps)";
            case 6: return "4K UHD (2160p · 60fps)";
            case RecordingCodecs.LEVEL_AUTO_MAX:
                return vietnamese ? "Tự động tối đa theo máy (Auto Max)" : "Auto Max (Best for device)";
            default: return vietnamese ? "Chuẩn (720p · 20fps)" : "Standard (720p · 20fps)";
        }
    }

    /**
     * Resolution, frame rate, bitrate and codec of a level (matches RecordingCodecs.VIDEO_QUALITIES).
     */
    static String detail(Context context, int level, String codec, boolean vietnamese) {
        if (level == RecordingCodecs.LEVEL_AUTO_MAX) {
            int autoLvl = CodecSupport.resolveAutoMaxVideoLevel(context, codec);
            String detected = label(autoLvl, vietnamese);
            return vietnamese
                ? ("Máy mạnh tự lên tới 4K60, máy yếu tự hạ mượt · Máy này: " + detected)
                : ("Scales up to 4K60 on flagships, smooth on weak phones · This device: " + detected);
        }
        String rate = "~" + RecordingCodecs.mbps(RecordingCodecs.videoBitRate(level, codec)) + " Mbps · "
            + RecordingCodecs.videoLabel(codec);
        switch (level) {
            case 0: return "480p · 15 fps · " + rate;
            case 2: return "720p · 30 fps · " + rate;
            case 3: return "1080p · 30 fps · " + rate;
            case 4: return "1080p · 60 fps · " + rate + " · " + (vietnamese ? "máy tầm trung/cao" : "mid/high-end phones");
            case 5: return "1440p (2K) · 60 fps · " + rate + " · " + (vietnamese ? "tự hạ nếu máy không hỗ trợ" : "auto-fallback if unsupported");
            case 6: return "2160p (4K) · 60 fps · " + rate + " · " + (vietnamese ? "flagship (tự hạ nếu máy yếu)" : "flagship (auto-fallback)");
            default: return "720p · 20 fps · " + rate;
        }
    }

    /** Settings row note; {@code warning[0]} is set when H.265 is chosen but this phone has no encoder for it. */
    static String summary(Context context, boolean vietnamese, boolean[] warning) {
        int level = current(context);
        String stored = CodecSupport.storedVideoCodec(context);
        warning[0] = RecordingCodecs.HEVC.equals(stored) && !CodecSupport.canEncodeHevc();
        if (warning[0]) {
            return label(level, vietnamese) + " · H.265: " + (vietnamese ? "máy không hỗ trợ, dùng H.264"
                : "not supported on this phone, using H.264");
        }
        return label(level, vietnamese) + " · " + detail(context, level, stored, vietnamese);
    }

    static int current(Context context) {
        int level = ZaxorPrefs.integer(context, ZaxorPrefs.CALL_RECORDING_VIDEO_QUALITY, DEFAULT);
        return level >= 0 && level <= RecordingCodecs.MAX_VIDEO_LEVEL ? level : DEFAULT;
    }

    static void show(Context context, boolean dark, boolean vietnamese, Runnable onChanged) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int accent = ZaloUi.accentColor(dark);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(context, 20), 0, dp(context, 12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(dp(context, 12));
        box.setBackground(background);

        TextView heading = ZaloUi.text(context, vietnamese ? "Chất lượng video" : "Video quality", dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
        box.addView(heading, matchWrap());

        boolean hevcAvailable = CodecSupport.canEncodeHevc();
        String[] codec = { CodecSupport.effectiveVideoCodec(context) };
        TextView codecNote = ZaloUi.text(context, "", dark);
        codecNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        codecNote.setPadding(dp(context, 20), dp(context, 4), dp(context, 20), dp(context, 4));
        TextView[] details = new TextView[RecordingCodecs.MAX_VIDEO_LEVEL + 1];
        Runnable refresh = () -> {
            fillNote(codecNote, dark, vietnamese, codec[0], hevcAvailable);
            for (int level = 0; level <= RecordingCodecs.MAX_VIDEO_LEVEL; level++) {
                if (details[level] != null) details[level].setText(detail(context, level, codec[0], vietnamese));
            }
        };
        CodecChoice.create(context, dark,
            new String[] { "H.264", "H.265" },
            new String[] { vietnamese ? "Tương thích" : "Compatible", vietnamese ? "Nhỏ hơn ~40%" : "~40% smaller" },
            new boolean[] { true, hevcAvailable },
            RecordingCodecs.HEVC.equals(codec[0]) ? 1 : 0,
            index -> {
                codec[0] = index == 1 ? RecordingCodecs.HEVC : RecordingCodecs.AVC;
                ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.CALL_RECORDING_VIDEO_CODEC, codec[0]).apply();
                refresh.run();
                if (onChanged != null) onChanged.run();
            }, box);
        box.addView(codecNote, matchWrap());

        int selected = current(context);
        // Display Auto Max first, then ascending 480p -> 4K 60fps inside a ScrollView so all screens fit cleanly.
        int[] displayOrder = { RecordingCodecs.LEVEL_AUTO_MAX, 0, 1, 2, 3, 4, 5, 6 };
        ScrollView radioScroll = new ScrollView(context);
        radioScroll.setVerticalScrollBarEnabled(false);
        LinearLayout radioList = new LinearLayout(context);
        radioList.setOrientation(LinearLayout.VERTICAL);
        radioScroll.addView(radioList, matchWrap());
        for (int level : displayOrder) {
            final int choice = level;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(context, 52));
            row.setPadding(dp(context, 14), dp(context, 4), dp(context, 20), dp(context, 4));
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                row.setBackgroundResource(ripple.resourceId);
            }
            RadioButton radio = new RadioButton(context);
            radio.setClickable(false);
            radio.setFocusable(false);
            radio.setChecked(level == selected);
            radio.setButtonTintList(new ColorStateList(
                new int[][] { { android.R.attr.state_checked }, { } },
                new int[] { accent, ZaloUi.secondaryText(dark) }));
            row.addView(radio, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout texts = new LinearLayout(context);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView title = ZaloUi.text(context, label(level, vietnamese)
                + (level == DEFAULT ? (vietnamese ? " (mặc định)" : " (default)") : ""), dark);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            if (level == selected) {
                title.setTextColor(accent);
                title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
            }
            texts.addView(title, matchWrap());
            TextView note = ZaloUi.text(context, detail(context, level, codec[0], vietnamese), dark);
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            note.setTextColor(ZaloUi.secondaryText(dark));
            texts.addView(note, matchWrap());
            details[level] = note;
            LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            textsParams.leftMargin = dp(context, 6);
            row.addView(texts, textsParams);
            row.setOnClickListener(view -> {
                ZaxorPrefs.of(context).edit()
                    .putInt(ZaxorPrefs.CALL_RECORDING_VIDEO_QUALITY, choice)
                    .putString(ZaxorPrefs.CALL_RECORDING_VIDEO_CODEC, codec[0])
                    .apply();
                dialog.dismiss();
                if (onChanged != null) onChanged.run();
            });
            radioList.addView(row, matchWrap());
        }
        int maxListH = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.56f);
        box.addView(radioScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.min(maxListH, dp(context, 440))));

        refresh.run();
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(context, 48), dp(context, 320));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static void fillNote(TextView note, boolean dark, boolean vietnamese, String codec, boolean hevcAvailable) {
        String text = RecordingCodecs.HEVC.equals(codec)
            ? (vietnamese ? "Giữ nguyên độ phân giải và tốc độ khung hình, dung lượng nhẹ hơn. Một số máy cũ hoặc trình duyệt có thể không phát được."
                : "Same resolution and fps at a lower bitrate. Some older phones or browsers may not play it.")
            : (vietnamese ? "Phát được trên mọi máy và trình duyệt." : "Plays on every phone and browser.");
        note.setTextColor(ZaloUi.secondaryText(dark));
        if (hevcAvailable) {
            note.setText(text);
            return;
        }
        String warning = "H.265: " + (vietnamese ? "Máy không hỗ trợ" : "This phone has no H.265 encoder.");
        android.text.SpannableString spanned = new android.text.SpannableString(text + "\n" + warning);
        spanned.setSpan(new android.text.style.ForegroundColorSpan(CodecChoice.WARNING), text.length() + 1,
            spanned.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        note.setText(spanned);
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
