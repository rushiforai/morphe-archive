package app.southstar21.extension.x.compat;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.shared.community.Diagnostics;
import app.southstar21.extension.shared.menu.Overlap;

/** Where Piko does something to the navigation bar too, and what comes of it. */
public final class Compatibility {
    /** Shown on the page. Update when the list was checked with another version. */
    public static final String CHECKED_WITH = "Piko 3.13.0"; // i18n: skip
    private static final int FEWEST_TABS = 2;

    private static final String BLUR = "newx.appearance.disable_blur", THEME = "newx.theme.dark_style",
            FONT = "newx.content.custom_font.enabled";

    private Compatibility() {
    }

    /** The name of Piko's own row in X's sidebar, or null while it has none there. */
    public static String pikoSidebarTitle() {
        return PikoSettings.drawerTitle();
    }

    /** @param tabs how many tabs X's bar has now, below 0 when that isn't known */
    public static List<Overlap> overlaps(int tabs) {
        List<Overlap> all = new ArrayList<>();
        if (!PikoSettings.installed()) return all;

        boolean edited = PikoSettings.has("newx.navigation.editor");
        boolean few = edited && tabs >= 0 && tabs < FEWEST_TABS;
        all.add(new Overlap("Navigation bar",
                "This bar shows the same tabs in the same order, with Piko's shortcuts and hidden badges. It needs two "
                        + "tabs or more: with fewer, X's own bar shows.")
                .where("Piko Settings > Navigation")
                .state(edited ? Overlap.State.SETTLED : Overlap.State.CLEAR,
                        !edited ? "Not in this build" : few ? "Fewer than two tabs, so X's own bar shows" : "Followed"));

        all.add(new Overlap("Disable Compose blur",
                "Takes the blur off X's own bars. This bar's glass has a blur of its own, set in the Glass garage.")
                .where("Piko Settings > Appearance").state(state(PikoSettings.on(BLUR)),
                        PikoSettings.on(BLUR) ? "On, without effect on this bar" : off(BLUR)));

        all.add(new Overlap("Theme", "This bar takes its colors from X's page, whichever theme that is in.")
                .where("Piko Settings > Appearance")
                .state(state(PikoSettings.has(THEME)), PikoSettings.has(THEME) ? "Followed" : "Not in this build"));

        all.add(new Overlap("Custom font", "The names in the Expressive bars stay in the phone's own font.")
                .where("Piko Settings > Appearance > Font style").state(state(PikoSettings.on(FONT)),
                        PikoSettings.on(FONT) ? "On, without effect on this bar" : off(FONT)));

        String switches = "newx.advanced.feature_switches.manage";
        all.add(new Overlap("Manage feature switches",
                "This bar needs X's glass layout, so that switch counts as on while this bar shows, whatever it is set to there.")
                .where("Piko Settings > Advanced > Feature switches").state(state(PikoSettings.has(switches)),
                        PikoSettings.has(switches) ? "This bar's switch is kept on" : "Not in this build"));
        return all;
    }

    /** Piko's changed settings that this one knows, for a report. Null when Piko isn't in this app. */
    public static List<String[]> changed() {
        if (!PikoSettings.installed()) return null;
        List<String[]> rows = new ArrayList<>();
        if (PikoSettings.on(BLUR)) rows.add(new String[]{"Disable Compose blur", "On", ""}); // i18n: skip
        String theme = Diagnostics.word("theme", PikoSettings.text(THEME, "")); // i18n: skip
        if (theme != null) rows.add(new String[]{"Theme", theme, ""}); // i18n: skip
        if (PikoSettings.on(FONT)) rows.add(new String[]{"Custom font", "On", ""}); // i18n: skip
        return rows;
    }

    private static Overlap.State state(boolean there) {
        return there ? Overlap.State.SETTLED : Overlap.State.CLEAR;
    }

    private static String off(String id) {
        return PikoSettings.has(id) ? "Off" : "Not in this build";
    }
}
