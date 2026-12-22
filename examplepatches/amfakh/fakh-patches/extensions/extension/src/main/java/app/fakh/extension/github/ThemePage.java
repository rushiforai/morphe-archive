/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * The Theme page: the link of a VS Code extension to save, then what light mode and dark mode look like (GitHub's
 * colors, the wallpaper's, or a color theme) with Pitch black under dark mode, then the icons of files. Each part is
 * there only when its patch was applied. A color card shows a few lines of code in its colors on its background. A
 * tap chooses a card, a long press on a saved theme offers to delete it.
 */
final class ThemePage {
    /**
     * The lines of the preview, as pairs of text and the token resource that colors it; null for plain text.
     */
    private static final String[][][] SAMPLE = {
            {{"// say hi", "c"}},
            {{"fun", "k"}, {" ", null}, {"hi", "e"}, {"(", null}, {"name", "smw"}, {") {", null}},
            {{"  val", "k"}, {" ", null}, {"n", "s1"}, {" = ", null}, {"42", "c1"}},
            {{"  return", "k"}, {" ", null}, {"\"hey\"", "pds"}},
            {{"}", null}},
    };

    private ThemePage() {
    }

    /** Fills the Settings page with the field for a link and the parts of the patches that were applied. */
    static void build(Activity from) {
        if (from == null) return;
        int[] colors = ChoiceSheets.colors(from);
        LinearLayout sections = new LinearLayout(from);
        sections.setOrientation(LinearLayout.VERTICAL);
        // The link field and the tabs stay in view; the grid under them scrolls.
        LinearLayout header = new LinearLayout(from);
        header.setOrientation(LinearLayout.VERTICAL);
        LinearLayout tabsRow = new LinearLayout(from);
        tabsRow.setOrientation(LinearLayout.VERTICAL);
        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> fill(from, sections, tabsRow, colors, refresh[0]);
        refresh[0].run();
        String hint = "";
        if (Features.has(CodeThemes.KEY) || Features.has(ChoiceSheets.FILE_ICON_THEME)) {
            hint = I18n.tr("Add more themes with a link from Open VSX Repository.");
            header.addView(ChoiceSheets.linkInput(from, colors, "https://open-vsx.org/search?q=theme", ThemePage::install,
                    saved -> installed(from, saved, refresh[0])));
        }
        header.addView(tabsRow);
        ChoiceSheets.showPage(from, hint, header, sections);
        paint(sections);
    }

    /** Whether the system is in dark mode. */
    private static boolean systemDark(Activity from) {
        return (from.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * The colors the page is drawn in under a color tab of the other mode, as a preview of what is chosen there: the
     * theme's, the wallpaper's or GitHub's own. Under any other tab the app's own, with {@code preview[0]} false.
     */
    private static int[] tabColors(Activity from, int[] colors, boolean[] preview) {
        boolean dark = tab != null && tab == 1;
        preview[0] = tab != null && tab < 2 && dark != systemDark(from);
        if (!preview[0]) return colors;
        CodeThemes.Theme theme = CodeThemes.chosen(dark);
        if (theme != null) {
            int fg = theme.foreground;
            int bg = theme.background;
            return new int[]{bg, fg, mix(fg, bg, 60), theme.accent};
        }
        if (CodeThemes.materialYou(dark) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return dark
                    ? new int[]{from.getColor(android.R.color.system_neutral1_900), from.getColor(android.R.color.system_neutral1_100),
                            from.getColor(android.R.color.system_neutral2_300), from.getColor(android.R.color.system_accent1_200)}
                    : new int[]{from.getColor(android.R.color.system_neutral1_10), from.getColor(android.R.color.system_neutral1_900),
                            from.getColor(android.R.color.system_neutral2_700), from.getColor(android.R.color.system_accent1_600)};
        }
        return dark ? new int[]{0xFF0D1117, 0xFFE6EDF3, 0xFF9198A1, 0xFF4493F8}
                : new int[]{0xFFFFFFFF, 0xFF1F2328, 0xFF59636E, 0xFF0969DA};
    }

    /** [percent] of [over] over [base]. */
    private static int mix(int over, int base, int percent) {
        return 0xFF000000 | ((android.graphics.Color.red(over) * percent + android.graphics.Color.red(base) * (100 - percent)) / 100) << 16
                | ((android.graphics.Color.green(over) * percent + android.graphics.Color.green(base) * (100 - percent)) / 100) << 8
                | ((android.graphics.Color.blue(over) * percent + android.graphics.Color.blue(base) * (100 - percent)) / 100);
    }

    /** Paints the page in the colors it was last filled with: the background only for a preview of the other mode. */
    private static void paint(LinearLayout sections) {
        if (!(sections.getTag() instanceof Object[])) return;
        Object[] state = (Object[]) sections.getTag();
        int[] page = (int[]) state[0];
        boolean preview = (Boolean) state[1];
        android.view.ViewParent parent = sections.getParent();
        while (parent != null && !(parent instanceof ScrollView)) parent = parent.getParent();
        if (parent == null || !(((ScrollView) parent).getParent() instanceof LinearLayout)) return;
        LinearLayout column = (LinearLayout) ((ScrollView) parent).getParent();
        if (preview) column.setBackgroundColor(page[0]);
        else column.setBackground(null);
        View hint = column.getChildAt(0);
        if (hint instanceof TextView) ((TextView) hint).setTextColor(page[2]);
        ChoiceSheets.restyle(column, page);
    }

    /** What the row of the page shows: a line for light mode, dark mode and, with its patch, the file icons. */
    static String summary() {
        String summary = I18n.tr("Light") + ": " + name(false) + "\n" + I18n.tr("Dark") + ": " + name(true);
        if (Features.has(ChoiceSheets.FILE_ICON_THEME)) {
            boolean own = Features.text(ChoiceSheets.FILE_ICON_THEME, "").isEmpty();
            summary += "\n" + I18n.tr("Icon") + ": " + (own ? I18n.tr("GitHub's icons") : ChoiceSheets.fileIconThemeName());
        }
        return summary;
    }

    /** The name of what colors a mode. */
    private static String name(boolean dark) {
        CodeThemes.Theme theme = CodeThemes.chosen(dark);
        if (theme != null) return theme.label;
        return CodeThemes.materialYou(dark) ? "Material You" : I18n.tr("GitHub's colors");
    }

    /**
     * Saves every kind of theme an extension brings whose patch was applied, from one download.
     *
     * @return The id of the extension.
     */
    static String install(String link) throws IOException {
        Map<File, IconThemeInstaller.Extractor> targets = new LinkedHashMap<>();
        if (Features.has(CodeThemes.KEY)) targets.put(CodeThemes.root(), CodeThemes::extract);
        if (Features.has(ChoiceSheets.FILE_ICON_THEME)) targets.put(FileIcons.root(), IconThemeInstaller::icons);
        String id = IconThemeInstaller.install(link, targets);
        CodeThemes.reload();
        return id;
    }

    /**
     * A new theme only joins the lists; one in use whose files the install replaced needs a restart.
     *
     * @return What the install brought, for the line under the field.
     */
    private static String installed(Activity from, String id, Runnable refresh) {
        boolean inUse = CodeThemes.choice(false).startsWith(id + "/") || CodeThemes.choice(true).startsWith(id + "/");
        if (id.equals(Features.text(ChoiceSheets.FILE_ICON_THEME, ""))) {
            FileIcons.use(new File(FileIcons.root(), id));
            inUse = true;
        }
        if (inUse) MaterialYou.showRestartBar(from);
        refresh.run();
        return I18n.tr("Installed") + "\n" + String.join("\n", all(id));
    }

    /** Everything an install brought: the color themes, then the icon theme. */
    private static List<String> all(String id) {
        List<String> lines = colorLines(id);
        lines.addAll(iconLines(id));
        return lines;
    }

    /** What a saved extension holds as color themes, a line per mode that has some. */
    private static List<String> colorLines(String id) {
        int light = 0;
        int dark = 0;
        if (Features.has(CodeThemes.KEY)) {
            for (CodeThemes.Theme theme : CodeThemes.list()) {
                if (!theme.dir.getName().equals(id)) continue;
                if (theme.dark) dark++;
                else light++;
            }
        }
        List<String> lines = new ArrayList<>();
        if (light > 0) lines.add(I18n.f("Light mode themes: %1$d", light));
        if (dark > 0) lines.add(I18n.f("Dark mode themes: %1$d", dark));
        return lines;
    }

    /** What a saved extension holds as an icon theme: how many of its icons the file names can pick. */
    private static List<String> iconLines(String id) {
        List<String> lines = new ArrayList<>();
        SavedTheme icons = SavedTheme.read(new File(FileIcons.root(), id));
        if (icons != null) lines.add(I18n.f("%1$d of %2$d icons mapped", icons.mapped, icons.total));
        return lines;
    }

    /** The tab in view: 0 light mode, 1 dark mode, 2 file icons; null until the page opens on the mode in use. */
    private static Integer tab;

    /** Fills the page: the row of tabs, which stays in view, and the grid of the tab in view (Pitch black goes under dark mode). */
    private static void fill(Activity from, LinearLayout sections, LinearLayout tabsRow, int[] base,
            Runnable refresh) {
        sections.removeAllViews();
        List<CodeThemes.Theme> saved = Features.has(CodeThemes.KEY) ? CodeThemes.list() : new ArrayList<>();
        boolean wallpaper = Features.has(MaterialYou.MATERIAL_YOU) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        boolean icons = Features.has(ChoiceSheets.FILE_ICON_THEME);
        if (tab == null) {
            tab = (from.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES ? 1 : 0;
        }
        if (tab == 2 && !icons) tab = 0;
        // A tab of the other mode previews its chosen theme on the whole page.
        boolean[] preview = new boolean[1];
        int[] colors = tabColors(from, base, preview);
        sections.setTag(new Object[]{colors, preview[0]});
        paint(sections);
        List<String> names = new ArrayList<>();
        names.add(I18n.tr("Light mode"));
        names.add(I18n.tr("Dark mode"));
        if (icons) names.add(I18n.tr("File icons"));
        tabsRow.removeAllViews();
        tabsRow.addView(tabs(from, colors, names, refresh));

        LinearLayout grid = new LinearLayout(from);
        grid.setOrientation(LinearLayout.VERTICAL);
        if (tab == 2) {
            ChoiceSheets.fillThemeGrid(from, grid, colors, refresh);
            sections.addView(grid);
            return;
        }
        boolean dark = tab == 1;
        CodeThemes.Theme chosen = CodeThemes.chosen(dark);
        boolean materialYou = CodeThemes.materialYou(dark);
        List<View> cards = new ArrayList<>();
        int background = dark ? 0xFF0D1117 : 0xFFFFFFFF;
        cards.add(ChoiceSheets.themeCard(from, colors, I18n.tr("GitHub's colors"), I18n.tr("Default"), null,
                preview(from, null, dark, dark ? 0xFFE6EDF3 : 0xFF1F2328), background,
                chosen == null && !materialYou, v -> choose(from, dark, "", refresh), null));
        if (wallpaper) cards.add(materialYouCard(from, colors, dark, chosen == null && materialYou, refresh));
        for (CodeThemes.Theme theme : saved) {
            if (theme.dark != dark) continue;
            File logoFile = theme.logo();
            Bitmap logo = logoFile == null ? null : BitmapFactory.decodeFile(logoFile.getPath());
            cards.add(ChoiceSheets.themeCard(from, colors, theme.label, theme.publisher(), logo,
                    preview(from, theme.colors, dark, theme.foreground), theme.background,
                    chosen != null && chosen.id.equals(theme.id), v -> choose(from, dark, theme.id, refresh), v -> {
                        confirmColors(from, colors, theme, logo, refresh);
                        return true;
                    }));
        }
        ChoiceSheets.addCardRows(from, grid, cards);
        sections.addView(grid);
        if (dark && Features.has(MaterialYou.AMOLED)) sections.addView(pitchBlack(from, colors));
    }

    /** One row of equal tabs, the one in view bold with an accent line under it. */
    private static View tabs(Activity from, int[] colors, List<String> names, Runnable refresh) {
        float density = from.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(from);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, Math.round(12 * density));
        for (int i = 0; i < names.size(); i++) {
            int index = i;
            boolean selected = tab == i;
            TextView label = new TextView(from);
            label.setText(names.get(i));
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            label.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            label.setTextColor(selected ? colors[3] : colors[2]);
            label.setPadding(0, Math.round(10 * density), 0, Math.round(10 * density));
            android.graphics.drawable.GradientDrawable line = new android.graphics.drawable.GradientDrawable();
            line.setColor(selected ? colors[3] : (colors[2] & 0xFFFFFF) | 0x33000000);
            android.graphics.drawable.LayerDrawable underline = new android.graphics.drawable.LayerDrawable(
                    new android.graphics.drawable.Drawable[]{line});
            underline.setLayerGravity(0, Gravity.BOTTOM);
            underline.setLayerHeight(0, Math.round((selected ? 3 : 1) * density));
            label.setBackground(underline);
            label.setOnClickListener(v -> {
                tab = index;
                refresh.run();
            });
            row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return row;
    }

    /** The card of the wallpaper's colors, previewed with its neutral and accent tones. */
    private static View materialYouCard(Activity from, int[] colors, boolean dark, boolean chosen, Runnable refresh) {
        int background = from.getColor(dark ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_10);
        int foreground = from.getColor(dark ? android.R.color.system_neutral1_50 : android.R.color.system_neutral1_900);
        Map<String, Integer> tokens = new HashMap<>();
        tokens.put("k", from.getColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600));
        tokens.put("e", from.getColor(dark ? android.R.color.system_accent3_200 : android.R.color.system_accent3_600));
        tokens.put("pds", from.getColor(dark ? android.R.color.system_accent2_200 : android.R.color.system_accent2_600));
        return ChoiceSheets.themeCard(from, colors, "Material You", I18n.tr("Wallpaper colors"), null,
                preview(from, tokens, dark, foreground), background, chosen,
                v -> choose(from, dark, CodeThemes.MATERIAL_YOU, refresh), null);
    }

    /** The switch of Pitch black, which turns the dark backgrounds of every choice black. */
    private static View pitchBlack(Activity from, int[] colors) {
        float density = from.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(from);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Math.round(4 * density), 0, 0, Math.round(12 * density));
        LinearLayout texts = new LinearLayout(from);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(from);
        title.setText(I18n.tr("Pitch black"));
        title.setTextColor(colors[1]);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        texts.addView(title);
        TextView line = new TextView(from);
        line.setText(I18n.tr("Black backgrounds in dark mode, with any theme."));
        line.setTextColor(colors[2]);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        texts.addView(line);
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Switch toggle = new Switch(from);
        toggle.setChecked(MaterialYou.pitchBlack());
        int[][] states = {{android.R.attr.state_checked}, {}};
        toggle.setThumbTintList(new ColorStateList(states, new int[]{colors[3], colors[2]}));
        toggle.setTrackTintList(new ColorStateList(states,
                new int[]{(colors[3] & 0x00FFFFFF) | 0x66000000, (colors[2] & 0x00FFFFFF) | 0x44000000}));
        toggle.setOnCheckedChangeListener((view, on) -> MaterialYou.setPitchBlack(from, on));
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        return row;
    }

    /** Chooses what a mode looks like: backgrounds apply at once, the rest after a restart. */
    private static void choose(Activity from, boolean dark, String choice, Runnable refresh) {
        CodeThemes.Theme chosen = CodeThemes.chosen(dark);
        String current = chosen != null ? chosen.id : CodeThemes.materialYou(dark) ? CodeThemes.MATERIAL_YOU : "";
        if (current.equals(choice)) return;
        CodeThemes.choose(dark, choice);
        ChoiceSheets.refreshSummary(ChoiceSheets.THEME);
        MaterialYou.reapply();
        MaterialYou.showRestartBar(from);
        ChoiceSheets.recreatePage(from);
    }

    /**
     * Asks whether to delete a saved extension from a color theme card: the sheet is titled with the variant held and
     * the pack goes whole, its color themes and its icon theme.
     */
    static void confirmColors(Activity from, int[] colors, CodeThemes.Theme theme, Bitmap logo, Runnable refresh) {
        List<String> lines = all(theme.dir.getName());
        lines.add(0, theme.extensionName);
        confirmPack(from, colors, theme.dir.getName(), theme.label, lines, logo, refresh);
    }

    /** Asks whether to delete a saved extension from an icon theme card: titled with the icon theme, the pack goes whole. */
    static void confirmIcons(Activity from, int[] colors, SavedTheme theme, Bitmap logo, Runnable refresh) {
        confirmPack(from, colors, theme.id, theme.displayName, all(theme.id), logo, refresh);
    }

    /** The sheet that deletes a saved extension, its color themes and its icon theme, and says how much goes. */
    private static void confirmPack(Activity from, int[] colors, String id, String title, List<String> lines,
            Bitmap logo, Runnable refresh) {
        ChoiceSheets.confirmDelete(from, colors, title, lines.toArray(new String[0]), logo, () -> {
            String prefix = id + "/";
            boolean inUse = CodeThemes.choice(false).startsWith(prefix) || CodeThemes.choice(true).startsWith(prefix);
            File colorDir = new File(CodeThemes.root(), id);
            if (colorDir.isDirectory()) CodeThemes.delete(colorDir);
            SavedTheme icons = SavedTheme.read(new File(FileIcons.root(), id));
            if (icons != null) ChoiceSheets.deleteTheme(from, icons, () -> { });
            ChoiceSheets.refreshSummary(ChoiceSheets.THEME);
            if (inUse) MaterialYou.showRestartBar(from);
            refresh.run();
        });
    }

    /**
     * A few lines of code in a theme's colors, or in the app's own for null.
     *
     * @param tokens     The colors of the theme's token resources, or null for the app's.
     * @param dark       Which of the app's colors stand in for the ones the theme lacks.
     * @param foreground The color of plain text.
     */
    private static View preview(Activity from, Map<String, Integer> tokens, boolean dark, int foreground) {
        float density = from.getResources().getDisplayMetrics().density;
        Context own = CodeThemes.inMode(from, dark);
        SpannableStringBuilder code = new SpannableStringBuilder();
        for (String[][] line : SAMPLE) {
            if (code.length() > 0) code.append('\n');
            for (String[] part : line) {
                int start = code.length();
                code.append(part[0]);
                int color = foreground;
                if (part[1] != null) {
                    Integer themed = tokens == null ? null : tokens.get(part[1]);
                    color = themed != null ? themed : CodeThemes.ownColor(own, part[1]);
                }
                code.setSpan(new ForegroundColorSpan(color), start, code.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        TextView view = new TextView(from);
        view.setText(code);
        view.setTypeface(Typeface.MONOSPACE);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        view.setSingleLine(false);
        view.setHorizontallyScrolling(false);
        int pad = Math.round(14 * density);
        view.setPadding(pad, pad, pad, pad);
        return view;
    }
}
