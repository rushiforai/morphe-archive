package app.template.extension.zalo.appearance;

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

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.SearchIndex;
import app.template.extension.zalo.ui.ZaloUi;

/** The "App icon" and "App name" rows in Nezumi's Settings and the picker pages they open. */
public final class AppIconPage {
    private AppIconPage() { }

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
            context.getResources().getDisplayMetrics());
    }

    /** The App icon row, then the App name row when the patch was given an alternate app name. */
    public static void addRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        list.addView(settingsRow(context, darkMode, vietnamese));
        boolean hasAltName;
        try {
            hasAltName = CustomIcon.hasAltName(context);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_APP_ICON_AND_NAME, "AppIconPage", "alternate name lookup failed", failure);
            hasAltName = false;
        }
        if (hasAltName) list.addView(nameRow(context, darkMode, vietnamese));
    }

    /** Settings row showing the active preset; opens the picker. */
    public static View settingsRow(Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("app_icon");
        String title = entry.title(vietnamese);
        View row = SearchIndex.row(context, entry, ZaloUi.icon(context, "more_grid", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> {
            ZaloUi.setRowNote(label, title, CustomIcon.NAMES[safeSelected(context)], darkMode);
        };
        update.run();
        row.setOnClickListener(view -> show(context, darkMode, vietnamese, update));
        return row;
    }

    /** Settings row showing the launcher name in use; opens the name picker. */
    private static View nameRow(Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("app_name");
        String title = entry.title(vietnamese);
        View row = SearchIndex.row(context, entry, ZaloUi.icon(context, "edit", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> ZaloUi.setRowNote(label, title, nameLabel(context, safeAltSelected(context)), darkMode);
        update.run();
        row.setOnClickListener(view -> showNames(context, darkMode, vietnamese, update));
        return row;
    }

    /** Launcher label of the active icon in the given name variant, as the launcher shows it (Clone package renames the usual one). */
    private static String nameLabel(Context context, boolean alt) {
        CharSequence label = null;
        try {
            label = CustomIcon.label(context, alt);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_APP_ICON_AND_NAME, "AppIconPage", "launcher label lookup failed", failure);
        }
        return label == null || label.length() == 0 ? "Zalo" : label.toString();
    }

    private static boolean safeAltSelected(Context context) {
        try {
            return CustomIcon.altSelected(context);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_APP_ICON_AND_NAME, "AppIconPage", "selected name lookup failed", failure);
            return false;
        }
    }

    private static int safeSelected(Context context) {
        try {
            return CustomIcon.selected(context);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_APP_ICON_AND_NAME, "AppIconPage", "selected icon lookup failed", failure);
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
            if (icon == null) icon = ZaloUi.icon(context, "more_grid", darkMode);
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

    private static void showNames(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Tên ứng dụng" : "App name", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        ImageView[] checks = new ImageView[2];
        boolean[] current = { safeAltSelected(context) };
        Runnable refresh = () -> {
            for (int variant = 0; variant < 2; variant++) {
                checks[variant].setVisibility((variant == 1) == current[0] ? View.VISIBLE : View.INVISIBLE);
            }
        };
        // Both choices keep the active icon, so each row previews the launcher entry it produces.
        Drawable icon = CustomIcon.icon(context, safeSelected(context));
        for (int variant = 0; variant < 2; variant++) {
            boolean alt = variant == 1;
            String name = nameLabel(context, alt);
            Drawable rowIcon = icon != null && icon.getConstantState() != null
                ? icon.getConstantState().newDrawable().mutate() : ZaloUi.icon(context, "edit", darkMode);
            View row = ZaloUi.row(context, name, rowIcon, false, darkMode, null, 64);
            checks[variant] = decorate(context, row, darkMode);
            row.setOnClickListener(view -> {
                if (alt == current[0]) return;
                confirmName(context, darkMode, vietnamese, alt, name, () -> {
                    current[0] = alt;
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
            ? "Chưa có. Thêm ảnh ở các option \"Custom icon\" của patch Custom app icon and name trong Morphe, rồi patch lại."
            : "Not added. Set the \"Custom icon\" options of the Custom app icon and name patch in Morphe, then patch again.";
        View row = ZaloUi.row(context, title, ZaloUi.icon(context, "more_grid", darkMode), false, darkMode, null, 72);
        decorate(context, row, darkMode);
        TextView label = ZaloUi.rowTitle(row);
        ZaloUi.setRowNote(label, title, hint, darkMode);
        row.setAlpha(0.6f);
        row.setOnClickListener(view -> Toast.makeText(context,
            vietnamese ? "Icon riêng phải được thêm khi patch" : "A custom icon must be added when patching",
            Toast.LENGTH_SHORT).show());
        return row;
    }

    /** Enlarges the row's leading icon to launcher-icon size and appends a hidden check mark. */
    private static ImageView decorate(Context context, View row, boolean darkMode) {
        ImageView check = new ImageView(context);
        check.setImageDrawable(ZaloUi.icon(context, "check", darkMode));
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

    private static String homeScreenWarning(boolean vietnamese) {
        return vietnamese
            ? "Biểu tượng Zalo trên màn hình chính sẽ bị gỡ, hãy thêm lại từ danh sách ứng dụng. "
                + "Trình khởi chạy có thể mất vài giây để cập nhật."
            : "Zalo's icon on your home screen will be removed; add it again from the app drawer. "
                + "The launcher may take a few seconds to update.";
    }

    private static void confirmName(Context context, boolean darkMode, boolean vietnamese, boolean alt, String name,
            Runnable onSwitched) {
        ZaloUi.confirm(context, darkMode,
            vietnamese ? "Đổi tên thành " + name + "?" : "Change name to " + name + "?",
            homeScreenWarning(vietnamese),
            vietnamese ? "Hủy" : "Cancel", vietnamese ? "Đổi" : "Change", null, () -> {
                boolean switched;
                try {
                    switched = CustomIcon.selectName(context, alt);
                } catch (RuntimeException failure) {
                    NezumiLog.e(Patch.CUSTOM_APP_ICON_AND_NAME, "AppIconPage", "switching app name failed", failure);
                    switched = false;
                }
                if (switched) onSwitched.run();
                else Toast.makeText(context, vietnamese ? "Không thể đổi tên" : "Unable to change the name",
                    Toast.LENGTH_SHORT).show();
            });
    }

    private static void confirm(Context context, boolean darkMode, boolean vietnamese, int preset, Runnable onSwitched) {
        String name = CustomIcon.NAMES[preset];
        ZaloUi.confirm(context, darkMode,
            vietnamese ? "Đổi biểu tượng thành " + name + "?" : "Change icon to " + name + "?",
            homeScreenWarning(vietnamese),
            vietnamese ? "Hủy" : "Cancel", vietnamese ? "Đổi" : "Change", null, () -> {
                boolean switched;
                try {
                    switched = CustomIcon.select(context, preset);
                } catch (RuntimeException failure) {
                    NezumiLog.e(Patch.CUSTOM_APP_ICON_AND_NAME, "AppIconPage", "switching app icon failed", failure);
                    switched = false;
                }
                if (switched) onSwitched.run();
                else Toast.makeText(context, vietnamese ? "Không thể đổi biểu tượng" : "Unable to change the icon",
                    Toast.LENGTH_SHORT).show();
            });
    }
}
