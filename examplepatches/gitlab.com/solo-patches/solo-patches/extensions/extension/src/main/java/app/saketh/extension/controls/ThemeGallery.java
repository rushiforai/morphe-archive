package app.saketh.extension.controls;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import app.saketh.extension.theme.CommunityTheme;
import app.saketh.extension.theme.CommunityTheme.Palette;
import app.saketh.extension.theme.ThemeArtwork;
import app.saketh.extension.theme.ThemeArtwork.Tab;

final class ThemeGallery {
    private static final String MATCH_THEME = "";
    private static final String STOCK = "stock";
    private static final String DEFAULT_PRESET = "WebNovel default";
    private static final String STOCK_ICONS = "WebNovel icons";
    private static final CommunityTheme[] PRESETS = CommunityTheme.values();
    private static final Tab[] TABS = {Tab.LIBRARY, Tab.FEATURED, Tab.WRITING, Tab.EXPLORE, Tab.PROFILE};
    private static final String[] STOCK_DRAWABLES = {"library", "featured_selected", "write", "explore", "profile"};
    private final ControlsUi ui;
    private final boolean dark;
    private final Runnable appearanceChanged;
    private int[] stockDrawableIds;
    private AlertDialog dialog;

    ThemeGallery(ControlsUi ui, boolean dark, Runnable appearanceChanged) {
        this.ui = ui;
        this.dark = dark;
        this.appearanceChanged = appearanceChanged;
    }

    void addAppearance(LinearLayout appearance) {
        LinearLayout entry = ui.column();
        entry.setPadding(ui.dp(16), ui.dp(4), ui.dp(16), ui.dp(14));
        CommunityTheme preset = PatchSettings.communityTheme();
        button(entry, "Theme Gallery: " + (preset == null ? DEFAULT_PRESET : preset.label), this::showGallery);
        button(entry, "Icon pack: " + iconPackLabel(PatchSettings.iconPackStyle()), this::showIconPacks);
        appearance.addView(entry);
    }

    private void showGallery() {
        CommunityTheme current = PatchSettings.communityTheme();
        String pack = PatchSettings.iconPackStyle();
        LinearLayout body = ui.column();
        body.addView(ui.text("Previews follow WebNovel’s light or dark appearance. Your icon pack choice stays the same.",
                13, ui.muted, false));
        PresetSelection selection = new PresetSelection();
        ui.section(body, "PREVIEWS");
        for (CommunityTheme theme : PRESETS) {
            addPreset(body, selection, theme, pack, theme == current);
        }
        ui.section(body, "RESET");
        addPreset(body, selection, null, pack, current == null);
        showDialog("Theme Gallery", body, () -> {
            CommunityTheme selected = (CommunityTheme) selection.checked.getTag();
            if (selected != current) {
                PatchSettings.setCommunityTheme(selected);
                appearanceChanged.run();
            }
        });
    }

    private void addPreset(LinearLayout body, PresetSelection selection, CommunityTheme theme,
                           String pack, boolean checked) {
        LinearLayout card = theme == null ? body : ui.card(body);
        String label = theme == null ? DEFAULT_PRESET : theme.label;
        String description = theme == null ? "Restore WebNovel’s appearance and keep your icon pack." : theme.description;
        RadioButton choice = radio(label);
        choice.setTag(theme);
        choice.setTypeface(null, Typeface.BOLD);
        choice.setContentDescription(label + ". " + description);
        choice.setOnClickListener(view -> selection.select(choice));
        if (checked) selection.select(choice);
        if (theme != null) {
            int inset = ui.dp(12);
            card.setPadding(inset, inset, inset, inset);
            card.setOnClickListener(view -> choice.performClick());
            card.setFocusable(false);
            card.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        card.addView(choice);
        TextView detail = ui.text(description, 13, ui.muted, false);
        detail.setPadding(0, 0, 0, ui.dp(8));
        detail.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.addView(detail);

        if (theme == null) return;
        Palette palette = theme.palette(dark);
        addReaderPreview(card, theme, palette);
        BottomBarPreview bar = new BottomBarPreview(card, theme, palette);
        bar.show(pack);
        bar.glyphs.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    private void showIconPacks() {
        CommunityTheme theme = PatchSettings.communityTheme();
        String current = PatchSettings.iconPackStyle();
        LinearLayout body = ui.column();
        body.addView(ui.text("Icon packs also change supported app and reader controls. Reopen WebNovel to refresh open screens.",
                13, ui.muted, false));
        previewLabel(body, "Bottom bar preview");
        BottomBarPreview bar = new BottomBarPreview(body, theme, theme == null ? null : theme.palette(dark));
        RadioGroup choices = addIconChoices(body, current);
        bar.show(selectedStyle(choices));
        choices.setOnCheckedChangeListener((group, id) -> bar.show(selectedStyle(group)));
        showDialog("Icon pack", body, () -> {
            String selected = selectedStyle(choices);
            if (!selected.equals(current)) {
                PatchSettings.setIconPackStyle(selected);
                appearanceChanged.run();
            }
        });
    }

    private RadioGroup addIconChoices(LinearLayout body, String current) {
        RadioGroup choices = new RadioGroup(ui.context);
        choices.setOrientation(RadioGroup.VERTICAL);
        addChoice(choices, MATCH_THEME, "Match theme", current);
        addChoice(choices, STOCK, STOCK_ICONS, current);
        for (CommunityTheme theme : PRESETS) addChoice(choices, theme.id, theme.label, current);
        if (choices.getCheckedRadioButtonId() == View.NO_ID) choices.check(choices.getChildAt(0).getId());
        body.addView(choices);
        return choices;
    }

    private void addChoice(RadioGroup choices, String style, String label, String current) {
        RadioButton choice = radio(label);
        choice.setId(View.generateViewId());
        choice.setTag(style);
        choices.addView(choice, new RadioGroup.LayoutParams(-1, -2));
        if (style.equals(current)) choices.check(choice.getId());
    }

    private RadioButton radio(String label) {
        RadioButton choice = new RadioButton(ui.context);
        choice.setText(label);
        choice.setTextColor(ui.text);
        choice.setTextSize(16);
        choice.setSingleLine(false);
        choice.setMinHeight(ui.dp(48));
        choice.setButtonTintList(ColorStateList.valueOf(ui.accent));
        return choice;
    }

    private static String selectedStyle(RadioGroup choices) {
        return (String) choices.findViewById(choices.getCheckedRadioButtonId()).getTag();
    }

    private void button(LinearLayout parent, String label, Runnable open) {
        Button button = ui.button(label, false);
        button.setSingleLine(false);
        button.setOnClickListener(view -> open.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = ui.dp(8);
        parent.addView(button, params);
    }

    private void showDialog(String title, LinearLayout body, Runnable apply) {
        int inset = ui.dp(16);
        LinearLayout panel = ui.column();
        TextView heading = ui.text(title, 18, ui.text, true);
        heading.setPadding(inset, inset, inset, ui.dp(12));
        if (Build.VERSION.SDK_INT >= 28) {
            panel.setAccessibilityPaneTitle(title);
            heading.setAccessibilityHeading(true);
        }
        panel.addView(heading);
        ui.divider(panel);

        body.setPadding(inset, ui.dp(8), inset, inset);
        ScrollView scroll = new ScrollView(ui.context);
        scroll.addView(body);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2, 1f));

        ui.divider(panel);
        LinearLayout footer = new LinearLayout(ui.context);
        footer.setBaselineAligned(false);
        footer.setPadding(inset, ui.dp(12), inset, inset);
        Button cancel = ui.button(ui.context.getString(android.R.string.cancel), false);
        Button confirm = ui.button("Apply", true);
        cancel.setSingleLine(false);
        confirm.setSingleLine(false);
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(0, -2, 1f);
        cancelParams.setMarginEnd(ui.dp(8));
        footer.addView(cancel, cancelParams);
        footer.addView(confirm, new LinearLayout.LayoutParams(0, -2, 1f));
        panel.addView(footer);

        AlertDialog opened = new AlertDialog.Builder(ui.context).setView(panel).create();
        opened.getWindow().setBackgroundDrawable(new InsetDrawable(ui.shape(ui.background, ui.border, 14), ui.dp(12)));
        opened.setCanceledOnTouchOutside(true);
        cancel.setOnClickListener(view -> opened.cancel());
        confirm.setOnClickListener(view -> {
            opened.dismiss();
            apply.run();
        });
        opened.setOnDismissListener(closed -> {
            if (dialog == closed) dialog = null;
        });
        dialog = opened;
        opened.show();
    }

    void close() {
        if (dialog != null) dialog.dismiss();
    }

    private void previewLabel(LinearLayout parent, String label) {
        TextView heading = ui.text(label, 13, ui.muted, true);
        heading.setPadding(0, ui.dp(12), 0, ui.dp(4));
        if (Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
        parent.addView(heading);
    }

    private static String iconPackLabel(String style) {
        if (STOCK.equals(style)) return STOCK_ICONS;
        CommunityTheme theme = CommunityTheme.fromId(style);
        return theme == null ? "Match theme" : theme.label;
    }

    private void addReaderPreview(LinearLayout card, CommunityTheme theme, Palette palette) {
        LinearLayout page = ui.column();
        page.setMinimumHeight(ui.dp(96));
        page.setGravity(Gravity.CENTER_VERTICAL);
        int inset = ui.dp(12);
        page.setPadding(inset, inset, inset, inset);
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        page.setBackground(ThemeArtwork.page(theme, dark));
        page.addView(ui.text("CHAPTER ONE", 11, palette.muted, true));
        page.addView(ui.text("The story begins.", 17, palette.text, false));
        card.addView(page);
    }

    private int stockDrawable(int index) {
        if (stockDrawableIds == null) {
            stockDrawableIds = new int[STOCK_DRAWABLES.length];
            String packageName = ui.context.getPackageName();
            for (int i = 0; i < stockDrawableIds.length; i++) {
                stockDrawableIds[i] = ui.context.getResources().getIdentifier("aep_nav_" + STOCK_DRAWABLES[i],
                        "drawable", packageName);
            }
        }
        return stockDrawableIds[index];
    }

    private static final class PresetSelection {
        private RadioButton checked;

        void select(RadioButton choice) {
            if (checked == choice) return;
            if (checked != null) checked.setChecked(false);
            choice.setChecked(true);
            checked = choice;
        }
    }

    private final class BottomBarPreview {
        private final CommunityTheme theme;
        private final int muted, accent;
        private final LinearLayout glyphs = new LinearLayout(ui.context);
        private final ImageView[] icons = new ImageView[TABS.length];

        BottomBarPreview(LinearLayout body, CommunityTheme theme, Palette palette) {
            this.theme = theme;
            muted = palette == null ? (dark ? Color.WHITE : Color.BLACK) : palette.muted;
            accent = palette == null ? (dark ? 0xff00ddd1 : 0xff00a298) : palette.accent;
            int surface = palette == null ? (dark ? Color.BLACK : 0xfff5f5f5) : palette.navigationSurface;
            int highlight = palette == null ? (0x33000000 | (accent & 0x00ffffff)) : palette.indicator;
            GradientDrawable indicator = ui.shape(highlight, Color.TRANSPARENT, 16);
            LinearLayout bar = ui.column();
            bar.setBackground(ui.shape(surface, ui.border, 10));
            int inset = ui.dp(4);
            bar.setPadding(inset, inset, inset, inset);
            glyphs.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            for (int i = 0; i < TABS.length; i++) {
                ImageView icon = new ImageView(ui.context);
                icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                if (TABS[i] == Tab.FEATURED) icon.setBackground(new InsetDrawable(indicator, inset));
                glyphs.addView(icon, new LinearLayout.LayoutParams(0, ui.dp(40), 1f));
                icons[i] = icon;
            }
            bar.addView(glyphs);
            body.addView(bar);
        }

        void show(String style) {
            CommunityTheme pack = CommunityTheme.forIconPack(style, theme);
            int size = ui.dp(24);
            for (int i = 0; i < TABS.length; i++) {
                Tab tab = TABS[i];
                int tint = tab == Tab.FEATURED ? accent : muted;
                ImageView icon = icons[i];
                if (pack == null) {
                    icon.setImageResource(stockDrawable(i));
                    icon.setImageTintList(ColorStateList.valueOf(tint));
                } else {
                    icon.setImageTintList(null);
                    icon.setImageDrawable(ThemeArtwork.icon(pack, tab, tint, size));
                }
            }
            glyphs.setContentDescription((pack == null ? STOCK_ICONS : pack.label + " icons")
                    + ": Library, Featured, Writing, Explore, and Profile.");
        }
    }
}
