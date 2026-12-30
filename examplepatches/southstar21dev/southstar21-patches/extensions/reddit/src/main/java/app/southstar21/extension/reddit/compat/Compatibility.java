package app.southstar21.extension.reddit.compat;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.southstar21.extension.shared.compat.MorphePreferences;
import app.southstar21.extension.shared.menu.Overlap;

/** Where Morphe Patches do something to the navigation bar too, and who gives way. */
public final class Compatibility {
    /** Shown on the page. Update when the list was checked with another version. */
    public static final String CHECKED_WITH = "Tested with Morphe Patches 2.8.0.";

    private static final String PAGE = "Morphe > Navigation";
    private static final String GLASS_BAR = "morphe_glass_navigation_bar";
    private static final String SEE_THROUGH_STATUS_BAR = "morphe_see_through_status_bar";

    private static final MorphePreferences STORED = new MorphePreferences(MorpheSettings.SETTINGS_CLASS);

    private Compatibility() {
    }

    /** At the start, from what's stored: whether Morphe Patches' own bar shows. Ours stays out of its way then. */
    public static boolean barYields(Context context) {
        return STORED.on(context, GLASS_BAR, false);
    }

    /** The same for their own way to let Home scroll under the status bar. */
    public static boolean topYields(Context context) {
        return STORED.on(context, SEE_THROUGH_STATUS_BAR, false);
    }

    /** Morphe Patches' changed settings, for a report. Null when they aren't in this app. */
    public static List<String[]> changed(Context context) {
        return STORED.changed(context, barYields(context) ? Collections.singleton(GLASS_BAR) : Collections.emptySet());
    }

    public static List<Overlap> overlaps(Context context) {
        List<Overlap> all = new ArrayList<>();
        if (!STORED.installed()) return all;

        Overlap glass = new Overlap("Custom bar style",
                "Morphe's own floating bar. With it on, theirs shows and this one stays away.").where("Morphe > Navigation > Bar style");
        all.add(MorpheSettings.on(GLASS_BAR)
                ? glass.state(Overlap.State.CLASHING, "On, so this bar stays away")
                .action("Turn off", true, () -> MorpheSettings.turnOff(GLASS_BAR))
                : glass.state(Overlap.State.CLEAR, "Off"));

        all.add(settled("Edit navigation bar", !MorpheSettings.value("morphe_navigation_bar_tabs", "").isEmpty(),
                "This bar shows the same buttons in the same order, shortcuts included. It needs two to six: with "
                        + "fewer or more, Reddit's own bar shows.", "Changed, and followed", "As Reddit has it"));
        all.add(settled("Swipe bar to change visibility", MorpheSettings.on("morphe_swipe_bottom_bar"),
                "A swipe up or down on the bar still tells Morphe to keep Reddit's bar visible or not, and it says so. This "
                        + "bar goes by its own Shrink while scrolling setting.", "On, without effect", "Off"));
        all.add(settled("Keep bar visible while scrolling", MorpheSettings.on("morphe_disable_bottom_bar_auto_hide"),
                "This bar goes by its own Shrink while scrolling setting.", "On, without effect", "Off"));
        all.add(settled("High-contrast buttons", MorpheSettings.on("morphe_high_contrast_navigation_buttons"),
                "The colors of this bar are set in its garage. Morphe's still count for the tabs at the top.",
                "On, without effect here", "Off"));
        all.add(settled("Icon size and label size", !"100".equals(MorpheSettings.value("morphe_navigation_icon_size", "100"))
                        || !"100".equals(MorpheSettings.value("morphe_navigation_label_size", "100")),
                "The sizes in this bar are set in its garage.", "Changed, without effect", "Default"));
        return all;
    }

    private static Overlap settled(String name, boolean active, String what, String now, String otherwise) {
        return new Overlap(name, what).where(PAGE)
                .state(active ? Overlap.State.SETTLED : Overlap.State.CLEAR, active ? now : otherwise);
    }
}
