package app.southstar21.extension.shared.menu;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The menu's first page: the logo, search, the bar as it is with its three styles, what belongs to it, the
 * app's own rows, Compatibility and the menu's own card.
 */
@SuppressWarnings("deprecation")
final class MenuHome {
    static final String LANGUAGE = "Language", RESET_ALL = "Reset all settings", STYLE = "Style",
            COMMUNITY = "Community", BUG = "Report a bug", SUGGEST = "Suggest a feature",
            THEMES = "Glass themes from other people.";
    /** What each style is, in {@link BarMenu}'s order. */
    private static final String[] ABOUT = {
            "A plain floating bar. The lightest on your phone, on any Android version.",
            "Clear glass that bends what's behind it. Needs Android 12 and works your phone harder.",
            "Bold shapes that spring, in your wallpaper's colors. Nearly as light as Solid."};

    private final PatchesMenu menu;
    private final Activity activity;
    private final float density;
    /** The live bar: the page built again keeps it, so it never starts over. */
    private View stage;

    MenuHome(PatchesMenu menu) {
        this.menu = menu;
        this.activity = menu.activity;
        this.density = menu.density;
    }

    private int dp(float value) {
        return menu.dp(value);
    }

    private Fluid.Palette pal() {
        return menu.pal();
    }

    static void detach(View view) {
        if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
    }

    String restartTitle() {
        return Tr.f("Restart %s", menu.app.name());
    }

    View build() {
        menu.pageBuilders.newPage();
        LinearLayout list = menu.pageList();
        Fluid.Palette p = pal();

        LogoBanner logo = new LogoBanner(activity, p);
        list.addView(logo, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(LogoBanner.HEIGHT_DP)));
        TextView version = Fluid.text(activity, menu.app.version, 12, p.sub, Typeface.DEFAULT);
        // The small title fades into the top bar once this has scrolled under it.
        version.setTag("bar_anchor");
        version.setGravity(Gravity.CENTER);
        version.setPadding(dp(4), 0, dp(4), dp(2));
        list.addView(version, PatchesMenu.matchWrap());

        View search = searchPill(Tr.n(menu.search.settingCount(), "Search 1 setting", "Search %s settings"));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.topMargin = dp(14);
        list.addView(search, searchLp);

        addStyle(list);
        addBar(list);
        addAppRows(list);
        addCompatibility(list);
        addCommunity(list);
        addOwn(list);
        return menu.shell(null, true, "Patches", list, null);
    }

    // region The bar

    private void addStyle(LinearLayout list) {
        list.addView(menu.sectionHeader(STYLE));
        if (stage == null) stage = BarMenu.stage(activity, menu.dark);
        else detach(stage);
        list.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BarMenu.STAGE_DP)));

        LinearLayout card = new LinearLayout(activity);
        card.setBackground(Fluid.card(activity, pal(), Fluid.CARD_RADIUS));
        card.setPadding(dp(8), dp(10), dp(8), dp(12));
        card.setTag("setting:" + MenuSearch.STYLE_KEY);
        // The style decides the menu's own colors too, once the tap has shown on the tile.
        card.addView(BarMenu.choice(activity, () -> card.postDelayed(() -> {
            if (!menu.closing && !menu.animating) menu.restyle(stage);
        }, 90)), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams cardLp = PatchesMenu.matchWrap();
        cardLp.topMargin = dp(12);
        list.addView(card, cardLp);
        list.addView(menu.footnote(BarSettings.ON.get() ? ABOUT[BarMenu.style()]
                : "The bar is off. Turn it on under Navigation bar."));
    }

    private void addBar(LinearLayout list) {
        list.addView(menu.sectionHeader(null));
        LinearLayout card = menu.cardView();
        int style = BarMenu.style();
        // Out of the live bar above it, which it shows too.
        card.addView(garageRow(style, () -> stage.isShown() ? stage : null));
        card.addView(divider());
        card.addView(row("tabs", MenuPages.BAR, null, Tr.t(BarSettings.ON.get() ? "On" : "Off"), pal().text,
                () -> menu.push(menu.pageBuilders::bar, true)));
        list.addView(card);
    }

    /** The row of a style's garage: its name and what its look is called now. */
    View garageRow(int style, java.util.function.Supplier<View> from) {
        return row(Garages.icon(style), Garages.name(style), null, Garages.look(style), pal().text,
                () -> Garages.open(activity, from.get(), style, this::afterGarage));
    }

    /** What a garage changed (the look, the style, Expressive's colors) shows on the page under it. */
    void afterGarage() {
        if (!menu.closing) menu.restyle(stage);
    }

    // endregion

    // region The app's own

    private void addAppRows(LinearLayout list) {
        String heading = null;
        LinearLayout card = null;
        for (MenuRow one : menu.app.rows()) {
            if (one.setting != null && !menu.app.shows(one.setting)) continue;
            if (card == null || !one.heading.equals(heading)) {
                heading = one.heading;
                list.addView(menu.sectionHeader(heading));
                card = menu.cardView();
                list.addView(card);
            } else {
                card.addView(one.setting != null ? menu.dividerView(22) : divider());
            }
            card.addView(appRow(one));
        }
    }

    private View appRow(MenuRow one) {
        if (one.setting != null) return menu.rows.withWarning(one.setting, menu.rows.row(one.setting));
        View row = row(one.icon, one.title, one.line, one.value == null ? null : Tr.t(one.value.get()), pal().text,
                () -> one.opens.accept(activity));
        row.setTag("setting:" + one.key());
        return row;
    }

    private void addCompatibility(LinearLayout list) {
        List<Overlap> overlaps = menu.app.overlaps(activity);
        if (overlaps == null) return;
        int clashing = Overlap.clashing(overlaps);
        list.addView(menu.sectionHeader(null));
        LinearLayout card = menu.cardView();
        card.addView(row(menu.pageBuilders.compatibilityIcon(clashing, 18), MenuPages.COMPATIBILITY,
                MenuPages.compatibilityLine(clashing), null, pal().text,
                () -> menu.push(menu.pageBuilders::compatibility, true)));
        list.addView(card);
    }

    /** Themes from other people, and reports from the app, where the build has the patch for them. */
    private void addCommunity(LinearLayout list) {
        Reports reports = menu.reports();
        if (reports == null) return;
        list.addView(menu.sectionHeader(COMMUNITY));
        LinearLayout card = menu.cardView();
        int text = pal().text;
        card.addView(tagged(MenuSearch.COMMUNITY_KEY, row("people", COMMUNITY, THEMES, null, text, menu.community()::open)));
        card.addView(divider());
        card.addView(tagged(MenuSearch.BUG_KEY, row("bug", BUG, "No account needed. You can follow it here once it's on GitHub.",
                null, text, () -> reports.reportBug(null))));
        card.addView(divider());
        card.addView(tagged(MenuSearch.SUGGEST_KEY, row("light", SUGGEST, "Something these patches should do.", null, text,
                reports::suggest)));
        card.addView(divider());
        card.addView(tagged(MenuSearch.REPORTS_KEY, row("list", Reports.TITLE, Reports.LINE, null, text, reports::open)));
        list.addView(card);
    }

    // endregion

    // region The menu's own

    private void addOwn(LinearLayout list) {
        list.addView(menu.sectionHeader("Menu"));
        LinearLayout card = menu.cardView();
        int text = pal().text;
        card.addView(tagged(MenuSearch.LANGUAGE_KEY, row("globe", LANGUAGE, null,
                menu.sheets.languageLabelWithFlag(MenuLanguage.choice(menu.app, activity)), text,
                () -> menu.sheets.showLanguages(menu::languageChanged))));
        card.addView(divider());
        card.addView(row("info", MenuPages.ABOUT, "Versions, source code, bug reports", null, text,
                () -> menu.push(menu.pageBuilders::about, true)));
        card.addView(divider());
        card.addView(tagged(MenuSearch.RESTART_KEY, row("restart", restartTitle(), null, null, text, this::askRestart)));
        card.addView(divider());
        card.addView(tagged(MenuSearch.RESET_KEY, row("reset", RESET_ALL, null, null, pal().danger, this::askReset)));
        list.addView(card);
    }

    private static View tagged(String key, View row) {
        row.setTag("setting:" + key);
        return row;
    }

    private void askRestart() {
        menu.sheets.confirm(restartTitle() + "?",
                Tr.f("%s closes and opens again. Changes that were waiting for a restart take effect.", menu.app.name()),
                "Restart", false,
                () -> PatchesMenu.restart(activity, menu.app));
    }

    private void askReset() {
        menu.sheets.confirm("Reset all settings?",
                "The bar and everything else in this menu go back to their defaults. Looks you saved in the garages stay.",
                "Reset", true, () -> menu.undo.resetWithUndo(Tr.t("Everything"), settings()));
    }

    /** Every setting in the menu: the bar's and the app's own. */
    List<Setting> settings() {
        List<Setting> all = new ArrayList<>(BarSettings.all());
        for (MenuRow one : menu.app.rows()) if (one.setting != null) all.add(one.setting);
        return shown(Values.once(all));
    }

    /** Those of {@code settings} this build has. */
    List<Setting> shown(List<Setting> settings) {
        List<Setting> out = new ArrayList<>();
        for (Setting s : settings) if (menu.app.shows(s)) out.add(s);
        return out;
    }

    // endregion

    // region Rows

    /** The line between two rows, from where the words start. */
    View divider() {
        View line = new View(activity);
        line.setBackgroundColor(pal().div);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Dims.hairline(density));
        lp.setMarginStart(dp(64));
        lp.setMarginEnd(dp(22));
        line.setLayoutParams(lp);
        return line;
    }

    View row(String icon, String title, String sub, String value, int titleColor, Runnable onClick) {
        Fluid.Palette p = pal();
        int color = titleColor == p.text ? p.icon : titleColor;
        return row(MenuIcons.line(icon, color, density, 18), title, sub, value, titleColor, onClick);
    }

    /** A row that opens something: its icon on a soft round backing, its name, and under it its value or a grey line. */
    View row(Drawable icon, String title, String sub, String value, int titleColor, Runnable onClick) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        row.setPaddingRelative(dp(16), dp(10), dp(20), dp(10));
        View well = Fluid.iconWell(activity, p, icon, 34, 18);
        row.addView(well, new LinearLayout.LayoutParams(dp(34), dp(34)));

        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        // In full, however large the phone's letters are.
        words.addView(Fluid.text(activity, title, 17, titleColor, Fluid.REGULAR));
        if (!TextUtils.isEmpty(value)) {
            words.addView(Fluid.value(activity, value, p));
        } else if (!TextUtils.isEmpty(sub)) {
            TextView line = Fluid.text(activity, sub, 14, p.sub, Typeface.DEFAULT);
            line.setPadding(0, dp(3), 0, 0);
            words.addView(line);
        }
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(14));
        row.addView(words, wordsLp);

        row.setBackground(menu.ripple());
        PatchesMenu.dipOnPress(row, well, PatchesMenu.PRESS_ICON);
        row.setOnClickListener(v -> {
            if (!menu.animating) onClick.run();
        });
        return row;
    }

    /** The search: a rounded field that opens the search page. */
    private View searchPill(String hint) {
        Fluid.Palette p = pal();
        LinearLayout pill = new LinearLayout(activity);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setMinimumHeight(dp(52));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(p.card);
        shape.setCornerRadius(dp(26));
        // The same bright edge as the cards.
        if (p.rim != 0) shape.setStroke(Math.max(1, dp(1)), p.rim);
        pill.setBackground(shape);
        pill.setPadding(dp(20), dp(6), dp(20), dp(6));
        ImageView glass = new ImageView(activity);
        glass.setImageDrawable(MenuIcons.line("search", p.sub, density, 20, 2.2f));
        pill.addView(glass, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView words = Fluid.text(activity, hint, 16, p.sub, Typeface.DEFAULT);
        words.setSingleLine(true);
        words.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(10));
        pill.addView(words, wordsLp);
        pill.setContentDescription(hint);
        pill.setOnClickListener(v -> {
            if (!menu.animating) menu.push(menu.search::build, true);
        });
        PatchesMenu.dipOnPress(pill, pill, PatchesMenu.PRESS_BUTTON);
        return pill;
    }

    // endregion
}
