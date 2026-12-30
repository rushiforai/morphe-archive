package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.RestartSplash;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.youtubemusic.compat.Compatibility;

/** The menu's first page: the logo, search, the included patches, Compatibility and the App card. */
@SuppressWarnings("deprecation")
final class MenuHome {
    private final SettingsMenu menu;
    private final Activity activity;
    private final float density;
    private final boolean dark;

    MenuHome(SettingsMenu menu) {
        this.menu = menu;
        this.activity = menu.activity;
        this.density = menu.density;
        this.dark = menu.dark;
    }

    private int dp(float value) {
        return menu.dp(value);
    }

    private Fluid.Palette pal() {
        return menu.pal();
    }

    View buildPatchList() {
        // Rows of a page that was left aren't on screen any more: nothing to refresh from here.
        menu.patchPages.bound = new ArrayList<>();
        menu.patchPages.pageRefresh = new ArrayList<>();
        LinearLayout list = menu.pageList();
        Fluid.Palette p = pal();

        // southstar21.dev's logo as a banner: the mark in its glass, "Made with love by southstar21.dev" under it.
        LogoArt logo = new LogoArt(activity, p.accent);
        logo.setContentDescription(Tr.t("southstar21.dev"));
        list.addView(logo, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(LogoArt.HEIGHT_DP)));
        String version = app.southstar21.extension.youtubemusic.BuildConfig.PATCHES_VERSION;
        TextView versionLine = Fluid.text(activity, version.startsWith("v") ? version : "v" + version, 12, p.sub,
                Typeface.DEFAULT);
        // The small title fades into the top bar once this has scrolled under it.
        versionLine.setTag("bar_anchor");
        versionLine.setGravity(Gravity.CENTER);
        versionLine.setPadding(dp(4), 0, dp(4), dp(2));
        list.addView(versionLine, SettingsMenu.matchWrap());

        int searchable = MenuSearch.settingCount(MenuSearch.searchIndex());
        if (searchable > 0) {
            View search = searchPill(Tr.n(searchable, "Search 1 setting", "Search %s settings"));
            LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            searchLp.topMargin = dp(14);
            list.addView(search, searchLp);
        }

        // The menu's language first, so it's found without reading the rest.
        list.addView(homeHeading(null));
        LinearLayout language = homeCard();
        language.addView(languageRow());
        list.addView(language);

        List<PatchSettings> patches = Patches.included();
        if (patches.isEmpty()) {
            list.addView(homeHeading(null));
            LinearLayout empty = homeCard();
            TextView message = Fluid.text(activity, "No patches with settings are included in this build.", 15, p.sub,
                    Typeface.DEFAULT);
            message.setPadding(dp(20), dp(16), dp(20), dp(16));
            empty.addView(message);
            list.addView(empty);
        } else {
            int on = 0;
            for (PatchSettings patch : patches) if (patch.isOn()) on++;
            list.addView(homeHeading("Installed patches"));
            LinearLayout patchCard = homeCard();
            for (int i = 0; i < patches.size(); i++) {
                PatchSettings patch = patches.get(i);
                if (i > 0) patchCard.addView(homeDivider(true));
                // Just its name, with how much of it is on under it in the accent.
                patchCard.addView(homeRow(PatchIcons.tile(patch.glyph, patch.color, density, 34), true, patch.title,
                        null, patch.statusText(), p.text, true, () -> openPatch(patch)));
            }
            list.addView(patchCard);
            list.addView(homeFootnote(Tr.f(patches.size() == 1
                    ? "%1$s of %2$s patch on. Patches not selected in Morphe Manager aren't listed."
                    : "%1$s of %2$s patches on. Patches not selected in Morphe Manager aren't listed.", on, patches.size())));
        }

        // Morphe Patches' settings that break these patches: always here, green while none is on.
        List<Compatibility.Clash> clashes = Compatibility.active();
        list.addView(homeHeading(null));
        LinearLayout compat = homeCard();
        View compatRow = homeRow(CompatibilityPage.icon(clashes, density, 22), false, CompatibilityPage.TITLE,
                CompatibilityPage.summary(clashes), null, p.text, true,
                () -> menu.push(() -> CompatibilityPage.build(menu), true));
        compatRow.setTag("setting:" + MenuSearch.COMPAT_KEY);
        compat.addView(compatRow);
        list.addView(compat);

        addCommunity(list);

        list.addView(homeHeading("App"));
        LinearLayout app = homeCard();
        View buttonRow = menu.rows.switchRow(Patches.MENU_BUTTON_SETTING);
        buttonRow.setTag("setting:" + Patches.MENU_BUTTON_SETTING.key);
        app.addView(buttonRow);
        app.addView(homeDivider(false));
        View performance = homeRow(PatchIcons.line("bolt", p.icon, density, 22), false, "Performance",
                Performance.LINE, null, p.text, true, () -> menu.push(this::buildPerformancePage, true));
        app.addView(wholeLine(performance));
        app.addView(homeDivider(false));
        View about = homeRow(PatchIcons.line("info", p.icon, density, 22), false, AboutPage.TITLE, AboutPage.LINE, null,
                p.text, true, () -> menu.push(() -> AboutPage.build(menu), true));
        about.setTag("setting:" + MenuSearch.ABOUT_KEY);
        app.addView(about);
        app.addView(homeDivider(false));
        View restart = homeRow(PatchIcons.line("restart", p.icon, density, 22), false, MenuSearch.RESTART_TITLE, null, null,
                p.text, false, () -> menu.sheets.confirm(Tr.t("Restart YouTube Music?"),
                        "YouTube Music closes and opens again, and whatever is playing stops. "
                                + "Changes that were waiting for a restart take effect.",
                        "Restart", false,
                        () -> RestartSplash.restart(activity, SettingsMenu.SPLASH, !SettingsMenu.restartChanged.isEmpty())));
        restart.setTag("setting:" + MenuSearch.RESTART_KEY);
        app.addView(restart);
        if (!patches.isEmpty()) {
            int red = p.danger;
            app.addView(homeDivider(false));
            View reset = homeRow(PatchIcons.line("reset", red, density, 22), false, MenuSearch.RESET_ALL_TITLE, null, null,
                    red, false, () -> menu.sheets.confirm("Reset all settings?",
                            "Every patch goes back to its defaults, and the menu's button comes back to the top bar.",
                            "Reset", true, this::resetAll));
            reset.setTag("setting:" + MenuSearch.RESET_ALL_KEY);
            app.addView(reset);
        }
        list.addView(app);

        return menu.shell(null, true, "Patches", list, null);
    }

    static final String COMMUNITY = "Community", BUG = "Report a bug", SUGGEST = "Suggest a feature",
            BUG_LINE = "No account needed. You can follow it here once it's on GitHub.",
            THEMES = "Glass themes from other people.",
            SUGGEST_LINE = "Something these patches should do.";

    /** Themes from other people, and reports from the app, where the build has the patch for them. */
    private void addCommunity(LinearLayout list) {
        Reports reports = menu.reports();
        if (reports == null) return;
        list.addView(homeHeading(COMMUNITY));
        LinearLayout card = homeCard();
        if (menu.community().hasThemes()) {
            addReportRow(card, MenuSearch.COMMUNITY_KEY, "people", COMMUNITY, THEMES, menu.community()::open);
            card.addView(homeDivider(false));
        }
        addReportRow(card, MenuSearch.BUG_KEY, "bug", BUG, BUG_LINE, () -> reports.reportBug(null));
        card.addView(homeDivider(false));
        addReportRow(card, MenuSearch.SUGGEST_KEY, "light", SUGGEST, SUGGEST_LINE, reports::suggest);
        card.addView(homeDivider(false));
        addReportRow(card, MenuSearch.REPORTS_KEY, "message", Reports.TITLE, Reports.LINE, reports::open);
        list.addView(card);
    }

    private void addReportRow(LinearLayout card, String key, String icon, String title, String line, Runnable open) {
        View row = wholeLine(actionRow(icon, title, line, open));
        row.setTag("setting:" + key);
        card.addView(row);
    }

    /** {@code row} with its line in full, on two lines. */
    static View wholeLine(View row) {
        View words = ((ViewGroup) row).getChildAt(1);
        if (words instanceof ViewGroup && ((ViewGroup) words).getChildCount() > 1
                && ((ViewGroup) words).getChildAt(1) instanceof TextView) {
            TextView line = (TextView) ((ViewGroup) words).getChildAt(1);
            line.setSingleLine(false);
            line.setMaxLines(2);
        }
        return row;
    }

    /** Performance: switches for older phones, to turn off what costs the most to draw. */
    View buildPerformancePage() {
        LinearLayout list = menu.pageList();
        list.addView(ArtHeader.build(activity, new PerformanceArt(activity), Art.HEIGHT_DP, "Performance", Performance.LINE));
        list.addView(menu.sectionHeader("Menu"));
        LinearLayout card = menu.cardView();
        card.addView(menu.rows.switchRow(Performance.LIGHTER_MENU));
        list.addView(card);
        if (Performance.glassIncluded()) {
            list.addView(menu.sectionHeader("Navigation bar"));
            LinearLayout bar = menu.cardView();
            bar.addView(menu.rows.switchRow(Performance.LIGHTWEIGHT_GLASS));
            list.addView(bar);
        }
        return menu.page("Patches", "Performance", list);
    }

    /** Every included patch and the menu's own settings back to their defaults. */
    private void resetAll() {
        List<Setting> all = new ArrayList<>();
        for (PatchSettings patch : Patches.included()) all.addAll(patch.settings());
        all.add(Patches.MENU_BUTTON_SETTING);
        all.add(Performance.LIGHTER_MENU);
        Map<Setting, Object> before = MenuRestart.restartValues(all);
        for (PatchSettings patch : Patches.included()) patch.reset(activity);
        Patches.MENU_BUTTON_SETTING.reset(activity);
        Performance.LIGHTER_MENU.reset(activity);
        Art.refreshAll();
        for (Map.Entry<Setting, Object> e : before.entrySet()) menu.restart.trackChange(e.getKey(), e.getValue(), e.getKey().value());
        menu.replaceTop();
    }

    /** Opens a patch's page, its icon flying from its row into the page. */
    void openPatch(PatchSettings patch) {
        menu.push(() -> menu.patchPages.buildPatchPage(patch), true);
    }

    /** A solid card for the home's rows. */
    LinearLayout homeCard() {
        LinearLayout card = new Fluid.RowCard(activity, dp(4), dp(4));
        card.setBackground(Fluid.card(activity, pal(), Fluid.CARD_RADIUS));
        return card;
    }

    /** A small grey heading over a card; an empty space without a title. */
    View homeHeading(String title) {
        if (TextUtils.isEmpty(title)) {
            View space = new View(activity);
            space.setLayoutParams(new LinearLayout.LayoutParams(1, dp(SettingsMenu.UNTITLED_GAP_DP)));
            return space;
        }
        TextView t = Fluid.text(activity, title, 14, pal().sub, Fluid.SEMIBOLD);
        // The list is inset 16dp already: 30dp from the screen's edge.
        t.setPadding(dp(14), dp(24), dp(14), dp(8));
        return t;
    }

    View homeFootnote(String value) {
        TextView t = Fluid.text(activity, value, 13, pal().sub, Typeface.DEFAULT);
        t.setLineSpacing(0f, SettingsMenu.FOOTNOTE_SPACING);
        t.setPadding(dp(14), dp(10), dp(14), 0);
        return t;
    }

    /** The line between two rows, from where the words start. */
    View homeDivider(boolean pastTile) {
        View line = new View(activity);
        line.setBackgroundColor(pal().div);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Dims.hairline(density));
        lp.setMarginStart(dp(64));
        lp.setMarginEnd(dp(22));
        line.setLayoutParams(lp);
        return line;
    }

    /**
     * A row of the home: a patch's colored tile (or a thin line icon on a soft round backing), its
     * name in plain words, a grey line under it or its value in the accent. Its tile flies into the
     * page it opens.
     */
    /** The Language row at the top of Home: the menu's language, picked in a sheet. YouTube Music keeps its own. */
    View languageRow() {
        Fluid.Palette p = pal();
        return homeRow(PatchIcons.line("globe", p.icon, density, 22), false, "Language", null,
                menu.sheets.languageLabelWithFlag(Settings.menuLanguage()), p.text, true,
                () -> menu.sheets.showLanguages(menu::languageChanged));
    }

    /** A row that does something at once: its icon, its name and a grey line. */
    View actionRow(String icon, String title, String line, Runnable onClick) {
        Fluid.Palette p = pal();
        return homeRow(PatchIcons.line(icon, p.icon, density, 22), false, title, line, null, p.text, false, onClick);
    }

    private View homeRow(android.graphics.drawable.Drawable iconDrawable, boolean tile, String title, String sub,
                         String value, int titleColor, boolean chevron, Runnable onClick) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        row.setPaddingRelative(dp(16), dp(10), dp(20), dp(10));

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(iconDrawable);
        if (tile) {
            // Only a patch's tile flies to and from its page's header.
            icon.setTag("row_icon:" + title);
            row.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));
        } else {
            row.addView(Fluid.iconWell(activity, p, iconDrawable, 34, 18), new LinearLayout.LayoutParams(dp(34), dp(34)));
        }

        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(activity, title, 17, titleColor, Fluid.REGULAR);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(name);
        if (!TextUtils.isEmpty(value)) {
            TextView v = Fluid.value(activity, value, p);
            v.setSingleLine(true);
            v.setEllipsize(TextUtils.TruncateAt.END);
            words.addView(v);
        } else if (!TextUtils.isEmpty(sub)) {
            TextView line = Fluid.text(activity, sub, 14, p.sub, Typeface.DEFAULT);
            line.setSingleLine(true);
            line.setEllipsize(TextUtils.TruncateAt.END);
            line.setPadding(0, dp(3), 0, 0);
            words.addView(line);
        }
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(14));
        row.addView(words, wordsLp);

        row.setBackground(menu.ripple());
        if (tile) SettingsMenu.dipOnPress(row, icon, SettingsMenu.PRESS_ICON);
        row.setOnClickListener(v -> {
            if (menu.animating) return;
            menu.sharedIcon = tile ? icon : null;
            onClick.run();
            menu.sharedIcon = null;
        });
        return row;
    }

    /** The home's search: a rounded field that opens the search page. */
    private View searchPill(String hint) {
        Fluid.Palette p = pal();
        LinearLayout pill = new LinearLayout(activity);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(p.card);
        shape.setCornerRadius(dp(26));
        // The same bright edge as the cards.
        shape.setStroke(Math.max(1, dp(1)), p.rim);
        pill.setBackground(shape);
        pill.setPadding(dp(20), 0, dp(20), 0);
        ImageView glass = new ImageView(activity);
        glass.setImageDrawable(PatchIcons.line("search", p.sub, density, 20, 2.2f));
        pill.addView(glass, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView words = Fluid.text(activity, hint, 16, p.sub, Typeface.DEFAULT);
        words.setSingleLine(true);
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(10));
        pill.addView(words, wordsLp);
        pill.setContentDescription(Tr.t(hint));
        pill.setClickable(true);
        pill.setOnClickListener(v -> {
            if (!menu.animating) menu.push(menu.search::buildSearchPage, true);
        });
        SettingsMenu.dipOnPress(pill, pill, SettingsMenu.PRESS_BUTTON);
        return pill;
    }
}
