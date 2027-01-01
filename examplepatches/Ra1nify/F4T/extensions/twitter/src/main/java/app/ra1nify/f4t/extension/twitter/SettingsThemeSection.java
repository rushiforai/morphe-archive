package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Theme picker section and theme options sheet. */
final class SettingsThemeSection {

    interface Host {
        HarpyTheme getTheme();

        List<HarpyTheme> getCustomThemes();

        int getSystemLightIndex();

        int getSystemDarkIndex();

        View buildHeader(String titleText, boolean showBack);

        LinearLayout.LayoutParams topMarginParams(int dpValue);

        int dp(float value);

        FrameLayout sheetOverlay();

        LinearLayout sheetPanel(FrameLayout overlay);

        void addSheetHandle(LinearLayout panel);

        View sheetRow(View overlay, HarpyIcons.Icon iconKind, String label,
                      int textColor, boolean bold, View.OnClickListener action);

        void attachSheet(FrameLayout overlay, LinearLayout panel);

        void dismissOverlay(View overlay);

        void onCreateCustomTheme();

        void onEditCustomTheme(int index);

        void onThemeSelected(int index);

        void onDeleteCustomTheme(int index);

        void onSystemThemeAssigned(boolean light, int index);
    }

    private final Activity activity;
    private final Host host;

    SettingsThemeSection(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
    }

    void build(LinearLayout content) {
        HarpyTheme theme = host.getTheme();
        List<HarpyTheme> customThemes = host.getCustomThemes();
        content.addView(host.buildHeader(HarpyI18n.t("settings.theme", "theme"), true),
                host.topMarginParams(8));
        List<HarpyTheme> presets = HarpyTheme.pickerThemes(activity);
        for (int i = 0; i < presets.size(); i++) {
            content.addView(buildThemeRow(presets.get(i), false),
                    i == 0 ? host.topMarginParams(8) : host.topMarginParams(10));
        }
        if (!customThemes.isEmpty()) {
            View divider = new View(activity);
            divider.setBackgroundColor(theme.divider);
            LinearLayout.LayoutParams divParams =
                    new LinearLayout.LayoutParams(-1, Math.max(1, host.dp(1)));
            divParams.topMargin = host.dp(12);
            content.addView(divider, divParams);
            for (HarpyTheme custom : customThemes) {
                content.addView(buildThemeRow(custom, true), host.topMarginParams(12));
            }
        }
        content.addView(buildCreateCustomRow(), host.topMarginParams(10));
    }

    private View buildCreateCustomRow() {
        HarpyTheme theme = host.getTheme();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(host.dp(16), host.dp(14), host.dp(16), host.dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.TRANSPARENT);
        bg.setStroke(host.dp(1), theme.divider);
        bg.setCornerRadius(host.dp(12));
        row.setBackground(bg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onCreateCustomTheme();
            }
        });
        ImageView plus = HarpyIcons.create(activity, HarpyIcons.Icon.PLUS,
                host.dp(20), theme.text);
        plus.setPadding(host.dp(4), host.dp(4), host.dp(4), host.dp(4));
        plus.setLayoutParams(new LinearLayout.LayoutParams(host.dp(28), host.dp(28)));
        row.addView(plus);
        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("settings.create_custom_theme",
                "create custom theme"));
        label.setTextSize(16);
        label.setTypeface(Fonts.comfortaaLight(activity));
        label.setTextColor(theme.text);
        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(-2, -2);
        labelParams.leftMargin = host.dp(12);
        label.setLayoutParams(labelParams);
        row.addView(label);
        return row;
    }

    private View buildThemeRow(final HarpyTheme preset, final boolean custom) {
        final HarpyTheme theme = host.getTheme();
        final int index = preset.index;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(host.dp(16), host.dp(10), host.dp(8), host.dp(10));
        GradientDrawable rowBg = new GradientDrawable();
        rowBg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        int[] bgSrc = preset.backgroundColors;
        if (bgSrc == null || bgSrc.length == 0) {
            rowBg.setColors(new int[]{preset.background, preset.background});
        } else if (bgSrc.length == 1) {
            rowBg.setColors(new int[]{bgSrc[0], bgSrc[0]});
        } else {
            rowBg.setColors(bgSrc.clone());
        }
        rowBg.setCornerRadius(host.dp(12));
        boolean selected = index == theme.index;
        boolean isLightAssigned = index == host.getSystemLightIndex();
        boolean isDarkAssigned = index == host.getSystemDarkIndex();
        boolean systemAssigned = isLightAssigned || isDarkAssigned;
        if (selected) {
            rowBg.setStroke(Math.max(1, host.dp(1)), theme.primary);
        } else if (systemAssigned) {
            rowBg.setStroke(Math.max(1, host.dp(1)), theme.divider);
        }
        row.setBackground(rowBg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (custom && index == host.getTheme().index) {
                    host.onEditCustomTheme(index);
                } else {
                    host.onThemeSelected(index);
                }
            }
        });

        TextView name = new TextView(activity);
        name.setText(preset.name);
        name.setTextSize(16);
        name.setTypeface(Fonts.comfortaaLight(activity));
        name.setTextColor(preset.text);
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

        boolean nightNow = SettingsPage.isNight(activity);
        if (isLightAssigned) {
            int tint = (selected && !nightNow) ? preset.secondary : preset.subtext;
            ImageView marker = HarpyIcons.create(activity, HarpyIcons.Icon.SUN,
                    host.dp(20), tint);
            marker.setPadding(host.dp(4), host.dp(4), host.dp(4), host.dp(4));
            marker.setLayoutParams(new LinearLayout.LayoutParams(host.dp(30), host.dp(30)));
            row.addView(marker);
        }
        if (isDarkAssigned) {
            int tint = (selected && nightNow) ? preset.secondary : preset.subtext;
            ImageView marker = HarpyIcons.create(activity, HarpyIcons.Icon.MOON,
                    host.dp(20), tint);
            marker.setPadding(host.dp(4), host.dp(4), host.dp(4), host.dp(4));
            LinearLayout.LayoutParams mp =
                    new LinearLayout.LayoutParams(host.dp(30), host.dp(30));
            if (isLightAssigned) mp.leftMargin = host.dp(4);
            marker.setLayoutParams(mp);
            row.addView(marker);
        }

        ImageView more = HarpyIcons.create(activity,
                HarpyIcons.Icon.ELLIPSIS_VERTICAL, host.dp(20), preset.text);
        more.setPadding(host.dp(8), host.dp(8), host.dp(8), host.dp(8));
        more.setLayoutParams(new LinearLayout.LayoutParams(host.dp(36), host.dp(36)));
        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showThemeSheet(preset, custom);
            }
        });
        row.addView(more);
        return row;
    }

    private void showThemeSheet(final HarpyTheme preset, final boolean custom) {
        final HarpyTheme theme = host.getTheme();
        final FrameLayout overlay = host.sheetOverlay();
        if (overlay == null) return;
        LinearLayout panel = host.sheetPanel(overlay);
        host.addSheetHandle(panel);
        TextView title = new TextView(activity);
        title.setText(preset.name);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, true));
        title.setTextColor(theme.accent);
        title.setGravity(Gravity.CENTER);
        title.setPadding(host.dp(16), host.dp(8), host.dp(16), host.dp(12));
        panel.addView(title);

        if (custom) {
            panel.addView(host.sheetRow(overlay, HarpyIcons.Icon.DELETE,
                    HarpyI18n.t("common.delete", "delete"),
                    theme.error, true, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            host.dismissOverlay(overlay);
                            host.onDeleteCustomTheme(preset.index);
                        }
                    }));
            panel.addView(host.sheetRow(overlay, HarpyIcons.Icon.EDIT,
                    HarpyI18n.t("common.edit", "edit"),
                    theme.text, false, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            host.dismissOverlay(overlay);
                            host.onEditCustomTheme(preset.index);
                        }
                    }));
        }
        final boolean isLightAssigned = preset.index == host.getSystemLightIndex();
        final boolean isDarkAssigned = preset.index == host.getSystemDarkIndex();
        panel.addView(host.sheetRow(overlay, HarpyIcons.Icon.SUN,
                isLightAssigned
                        ? HarpyI18n.t("settings.used_light_theme",
                                "used as system light theme")
                        : HarpyI18n.t("settings.use_light_theme",
                                "use as system light theme"),
                isLightAssigned ? theme.accent : theme.text, isLightAssigned,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.dismissOverlay(overlay);
                        host.onSystemThemeAssigned(true, preset.index);
                    }
                }));
        panel.addView(host.sheetRow(overlay, HarpyIcons.Icon.MOON,
                isDarkAssigned
                        ? HarpyI18n.t("settings.used_dark_theme",
                                "used as system dark theme")
                        : HarpyI18n.t("settings.use_dark_theme",
                                "use as system dark theme"),
                isDarkAssigned ? theme.accent : theme.text, isDarkAssigned,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.dismissOverlay(overlay);
                        host.onSystemThemeAssigned(false, preset.index);
                    }
                }));
        host.attachSheet(overlay, panel);
    }
}
