package app.template.extension.zalo.appearance;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;

/** The "App icon" row in Nezumi's Settings and the icon picker page it opens. */
public final class AppIconPage {
    private AppIconPage() { }

    private static final int BLUE = 0xFF0068FF;

    private static final int BLUE_DARK = 0xFF3D8BFF;

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
            context.getResources().getDisplayMetrics());
    }

    /** Settings row showing the active preset; opens the picker. */
    public static View settingsRow(Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Biểu tượng ứng dụng" : "App icon";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "more_grid", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> {
            String current = CustomIcon.NAMES[safeSelected(context)];
            SpannableString text = new SpannableString(title + "\n" + current);
            text.setSpan(new RelativeSizeSpan(0.8f), title.length() + 1, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new ForegroundColorSpan(darkMode ? 0xFFA3A9B1 : 0xFF6B7280), title.length() + 1, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            label.setSingleLine(false);
            label.setMaxLines(2);
            label.setText(text);
        };
        update.run();
        row.setOnClickListener(view -> show(context, darkMode, vietnamese, update));
        return row;
    }

    private static int safeSelected(Context context) {
        try {
            return CustomIcon.selected(context);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_APP_ICON, "AppIconPage", "selected icon lookup failed", failure);
            return CustomIcon.ORIGINAL;
        }
    }

    private static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Biểu tượng ứng dụng" : "App icon", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        int count = CustomIcon.count();
        ImageView[] checks = new ImageView[count];
        int[] current = { safeSelected(context) };
        Runnable refresh = () -> {
            for (int preset = 0; preset < count; preset++) {
                if (checks[preset] != null) checks[preset].setVisibility(preset == current[0] ? View.VISIBLE : View.INVISIBLE);
            }
        };
        for (int preset = 0; preset < count; preset++) {
            // Custom is only declared when the patch was given custom images; otherwise show how to add one.
            if (!CustomIcon.exists(context, preset)) {
                if (preset == CustomIcon.CUSTOM) list.addView(customPlaceholder(context, darkMode, vietnamese));
                continue;
            }
            int choice = preset;
            Drawable icon = CustomIcon.icon(context, preset);
            if (icon == null) icon = ZaloUi.zdsIcon(context, "more_grid", darkMode);
            View row = ZaloUi.row(context, CustomIcon.NAMES[preset], icon, false, darkMode, null, 64);
            checks[preset] = decorate(context, row, darkMode);
            row.setOnClickListener(view -> {
                if (choice == current[0]) return;
                confirm(context, darkMode, vietnamese, choice, () -> {
                    current[0] = choice;
                    refresh.run();
                    onChanged.run();
                });
            });
            list.addView(row);
        }
        refresh.run();
        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /**
     * Dimmed "Custom" row for builds patched without custom images. A launcher icon must be an APK
     * resource, so the only way to add one is the patch's "Custom icon" options and a re-patch.
     */
    private static View customPlaceholder(Context context, boolean darkMode, boolean vietnamese) {
        String title = CustomIcon.NAMES[CustomIcon.CUSTOM];
        String hint = vietnamese
            ? "Chưa có. Thêm ảnh ở các option \"Custom icon\" của patch Custom app icon trong Morphe, rồi patch lại."
            : "Not added. Set the \"Custom icon\" options of the Custom app icon patch in Morphe, then patch again.";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "more_grid", darkMode), false, darkMode, null, 72);
        decorate(context, row, darkMode);
        TextView label = ZaloUi.rowTitle(row);
        if (label != null) {
            SpannableString text = new SpannableString(title + "\n" + hint);
            text.setSpan(new RelativeSizeSpan(0.8f), title.length() + 1, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new ForegroundColorSpan(darkMode ? 0xFFA3A9B1 : 0xFF6B7280), title.length() + 1, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            label.setSingleLine(false);
            label.setMaxLines(3);
            label.setText(text);
        }
        row.setAlpha(0.6f);
        row.setOnClickListener(view -> Toast.makeText(context,
            vietnamese ? "Icon riêng phải được thêm khi patch" : "A custom icon must be added when patching",
            Toast.LENGTH_SHORT).show());
        return row;
    }

    /** Enlarges the row's leading icon to launcher-icon size and appends a hidden check mark. */
    private static ImageView decorate(Context context, View row, boolean darkMode) {
        ImageView check = new ImageView(context);
        int checkId = context.getResources().getIdentifier("zds_ic_check_line_24", "drawable", context.getPackageName());
        if (checkId != 0) check.setImageResource(checkId);
        check.setImageTintList(ColorStateList.valueOf(darkMode ? BLUE_DARK : BLUE));
        check.setVisibility(View.INVISIBLE);
        if (!(row instanceof ViewGroup) || ((ViewGroup) row).getChildCount() == 0
                || !(((ViewGroup) row).getChildAt(0) instanceof LinearLayout)) {
            return check;
        }
        LinearLayout content = (LinearLayout) ((ViewGroup) row).getChildAt(0);
        View leading = content.getChildAt(0);
        if (leading != null && !(leading instanceof TextView)) {
            ViewGroup.LayoutParams params = leading.getLayoutParams();
            params.width = dp(context, 40);
            params.height = dp(context, 40);
            leading.setLayoutParams(params);
        }
        content.addView(check, new LinearLayout.LayoutParams(dp(context, 24), dp(context, 24)));
        return check;
    }

    private static void confirm(Context context, boolean darkMode, boolean vietnamese, int preset, Runnable onSwitched) {
        String name = CustomIcon.NAMES[preset];
        ZaloUi.confirm(context, darkMode,
            vietnamese ? "Đổi biểu tượng thành " + name + "?" : "Change icon to " + name + "?",
            vietnamese
                ? "Biểu tượng Zalo trên màn hình chính sẽ bị gỡ, hãy thêm lại từ danh sách ứng dụng. "
                    + "Trình khởi chạy có thể mất vài giây để cập nhật."
                : "Zalo's icon on your home screen will be removed; add it again from the app drawer. "
                    + "The launcher may take a few seconds to update.",
            vietnamese ? "Hủy" : "Cancel", vietnamese ? "Đổi" : "Change", null, () -> {
                boolean switched;
                try {
                    switched = CustomIcon.select(context, preset);
                } catch (RuntimeException failure) {
                    NezumiLog.e(Patch.CUSTOM_APP_ICON, "AppIconPage", "switching app icon failed", failure);
                    switched = false;
                }
                if (switched) onSwitched.run();
                else Toast.makeText(context, vietnamese ? "Không thể đổi biểu tượng" : "Unable to change the icon",
                    Toast.LENGTH_SHORT).show();
            });
    }
}
