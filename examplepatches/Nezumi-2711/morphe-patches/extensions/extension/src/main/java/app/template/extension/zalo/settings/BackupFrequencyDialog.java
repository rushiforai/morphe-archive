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

import app.template.extension.zalo.backup.BackupFrequency;
import app.template.extension.zalo.ui.ZaloUi;

/** "Auto-backup frequency" choice: Zalo default or every 1/2/6/12 hours. Tapping a choice saves it and closes the dialog. */
final class BackupFrequencyDialog {
    private BackupFrequencyDialog() { }

    /** Data-use warning shown on the settings row. */
    static String warning(boolean vietnamese) {
        return vietnamese
            ? "Mỗi lần sao lưu tải lên toàn bộ dữ liệu tin nhắn (tới ~75 MB), nên chỉ sao lưu qua Wi-Fi"
            : "Each backup uploads the whole chat database (up to ~75 MB), so Wi-Fi only is recommended";
    }

    /** Settings row note: the current choice, then the data-use warning. */
    static String summary(Context context, boolean vietnamese) {
        return BackupFrequency.label(BackupFrequency.current(context), vietnamese) + " · " + warning(vietnamese);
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

        TextView heading = ZaloUi.text(context, vietnamese ? "Tần suất sao lưu tự động" : "Auto-backup frequency", dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
        box.addView(heading, matchWrap());

        TextView note = ZaloUi.text(context, vietnamese
            ? "Chỉ rút ngắn khoảng cách giữa các lần sao lưu tự động; nếu Zalo đặt khoảng ngắn hơn thì giữ của Zalo. "
                + "Zalo cần đang chạy và sao lưu tự động đang bật. " + warning(true) + "."
            : "Only shortens the time between automatic backups; Zalo's own interval is kept when it is shorter. "
                + "Zalo must be running with automatic backup turned on. " + warning(false) + ".", dark);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTextColor(ZaloUi.secondaryText(dark));
        note.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
        box.addView(note, matchWrap());

        int selected = BackupFrequency.current(context);
        for (int hours : BackupFrequency.CHOICES) {
            final int choice = hours;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(context, 48));
            row.setPadding(dp(context, 14), dp(context, 4), dp(context, 20), dp(context, 4));
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                row.setBackgroundResource(ripple.resourceId);
            }
            RadioButton radio = new RadioButton(context);
            radio.setClickable(false);
            radio.setFocusable(false);
            radio.setChecked(hours == selected);
            radio.setButtonTintList(new ColorStateList(
                new int[][] { { android.R.attr.state_checked }, { } },
                new int[] { accent, ZaloUi.secondaryText(dark) }));
            row.addView(radio, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView title = ZaloUi.text(context, BackupFrequency.label(hours, vietnamese)
                + (hours == BackupFrequency.DEFAULT ? (vietnamese ? " (mặc định)" : " (default)") : ""), dark);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            if (hours == selected) {
                title.setTextColor(accent);
                title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
            }
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            titleParams.leftMargin = dp(context, 6);
            row.addView(title, titleParams);
            row.setOnClickListener(view -> {
                BackupFrequency.set(context, choice);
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
