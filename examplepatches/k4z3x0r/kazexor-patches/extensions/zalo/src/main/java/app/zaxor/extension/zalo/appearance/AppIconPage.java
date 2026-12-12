/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.appearance;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.ui.ZaloUi;

/** The "App icon" row in Zaxor Settings and the icon picker page it opens. */
public final class AppIconPage {
    private AppIconPage() { }

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
            context.getResources().getDisplayMetrics());
    }

    /** Settings row showing the active preset; opens the picker. */
    public static View settingsRow(Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Biểu tượng & ngụy trang tên ứng dụng" : "App icon & disguise name";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "more_grid", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> {
            ZaloUi.setRowNote(label, title, CustomIcon.displayName(safeSelected(context), vietnamese), darkMode);
        };
        update.run();
        row.setOnClickListener(view -> show(context, darkMode, vietnamese, update));
        return row;
    }

    private static int safeSelected(Context context) {
        try {
            return CustomIcon.selected(context);
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_APP_ICON, "AppIconPage", "selected icon lookup failed", failure);
            return CustomIcon.ORIGINAL;
        }
    }

    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Biểu tượng ứng dụng" : "App icon", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        int count = CustomIcon.count();
        ImageView[] checks = new ImageView[count];
        int[] current = { safeSelected(context) };
        Runnable refresh = () -> {
            for (int preset = 0; preset < count; preset++) {
                if (checks[preset] != null) checks[preset].setVisibility(preset == current[0] ? View.VISIBLE : View.INVISIBLE);
            }
        };
        boolean disguiseHeaderAdded = false;
        for (int preset = 0; preset < count; preset++) {
            // Custom is only declared when the patch was given custom images; otherwise show how to add one.
            if (!CustomIcon.exists(context, preset)) {
                if (preset == CustomIcon.CUSTOM) list.addView(customPlaceholder(context, darkMode, vietnamese));
                continue;
            }
            if (!disguiseHeaderAdded && CustomIcon.isDisguisePreset(preset)) {
                disguiseHeaderAdded = true;
                ZaloUi.addGroup(list, context,
                    vietnamese ? "Ngụy trang tên ứng dụng (Launcher)" : "Disguise app name (Launcher)",
                    darkMode);
            }
            int choice = preset;
            Drawable icon = CustomIcon.icon(context, preset);
            if (icon == null) icon = ZaloUi.zdsIcon(context, "more_grid", darkMode);
            View row = ZaloUi.row(context, CustomIcon.displayName(preset, vietnamese), icon, false, darkMode, null, 64);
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
        String title = CustomIcon.displayName(CustomIcon.CUSTOM, vietnamese);
        String hint = vietnamese
            ? "Chưa có biểu tượng riêng. Hãy thêm ảnh ở mục tùy chọn biểu tượng khi đóng gói lại bằng Morphe."
            : "Not added. Set the \"Custom icon\" options of the Custom app icon patch in Morphe, then patch again.";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "more_grid", darkMode), false, darkMode, null, 72);
        decorate(context, row, darkMode);
        TextView label = ZaloUi.rowTitle(row);
        ZaloUi.setRowNote(label, title, hint, darkMode);
        row.setAlpha(0.6f);
        row.setOnClickListener(view -> Toast.makeText(context,
            vietnamese ? "Biểu tượng riêng cần được thêm lúc đóng gói bản cài đặt" : "A custom icon must be added when patching",
            Toast.LENGTH_SHORT).show());
        return row;
    }

    /** Enlarges the row's leading icon to launcher-icon size and appends a hidden check mark. */
    private static ImageView decorate(Context context, View row, boolean darkMode) {
        ImageView check = new ImageView(context);
        int checkId = context.getResources().getIdentifier("zds_ic_check_line_24", "drawable", context.getPackageName());
        if (checkId != 0) check.setImageResource(checkId);
        check.setImageTintList(ColorStateList.valueOf(ZaloUi.accentColor(darkMode)));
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
        String name = CustomIcon.displayName(preset, vietnamese);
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
                    ZaxorLog.e(Patch.CUSTOM_APP_ICON, "AppIconPage", "switching app icon failed", failure);
                    switched = false;
                }
                if (switched) onSwitched.run();
                else Toast.makeText(context, vietnamese ? "Không thể đổi biểu tượng" : "Unable to change the icon",
                    Toast.LENGTH_SHORT).show();
            });
    }
}
