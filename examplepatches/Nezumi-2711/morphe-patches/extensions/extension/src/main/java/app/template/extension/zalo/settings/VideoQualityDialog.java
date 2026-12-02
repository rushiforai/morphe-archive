package app.template.extension.zalo.settings;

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

import app.template.extension.zalo.ui.ZaloUi;

/** "Video quality" of call recording: three radios; a tap saves the level and closes the dialog. */
final class VideoQualityDialog {
    private VideoQualityDialog() { }

    static final int DEFAULT = 1;

    /** Short name of a level, for the settings row note. */
    static String label(int level, boolean vietnamese) {
        switch (level) {
            case 0: return vietnamese ? "Thấp" : "Low";
            case 2: return vietnamese ? "Cao" : "High";
            default: return vietnamese ? "Chuẩn" : "Standard";
        }
    }

    /** Resolution, frame rate and bitrate of a level (matches CallVideoCapture.QUALITIES). */
    static String detail(int level, boolean vietnamese) {
        switch (level) {
            case 0: return "480p · 15 fps · ~1.5 Mbps";
            case 2: return "720p · 30 fps · ~5 Mbps · " + (vietnamese ? "có thể giật lag trên máy yếu" : "may lag on weak phones");
            default: return "720p · 20 fps · ~3 Mbps";
        }
    }

    static int current(Context context) {
        int level = NezumiPrefs.integer(context, NezumiPrefs.CALL_RECORDING_VIDEO_QUALITY, DEFAULT);
        return level >= 0 && level <= 2 ? level : DEFAULT;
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

        int selected = current(context);
        for (int level = 0; level <= 2; level++) {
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
            TextView note = ZaloUi.text(context, detail(level, vietnamese), dark);
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            note.setTextColor(ZaloUi.secondaryText(dark));
            texts.addView(note, matchWrap());
            LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            textsParams.leftMargin = dp(context, 6);
            row.addView(texts, textsParams);
            row.setOnClickListener(view -> {
                NezumiPrefs.of(context).edit().putInt(NezumiPrefs.CALL_RECORDING_VIDEO_QUALITY, choice).apply();
                dialog.dismiss();
                if (onChanged != null) onChanged.run();
            });
            box.addView(row, matchWrap());
        }

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(context, 48), dp(context, 320));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
