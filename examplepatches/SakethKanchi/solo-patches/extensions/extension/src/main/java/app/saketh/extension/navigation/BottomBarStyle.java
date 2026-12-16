package app.saketh.extension.navigation;

import android.view.View;
import android.widget.TextView;
import app.saketh.extension.controls.PatchSettings;

/** Bottom bar label visibility and height, chosen in Patch controls > Bottom tabs. */
public final class BottomBarStyle {
    public static final String LABELS = "bottom_bar_labels", HEIGHT = "bottom_bar_height", FLOATING = "bottom_bar_floating";
    public static final String SHRINK = "bottom_bar_shrink_while_scrolling";
    public static final String ALWAYS = "always", SELECTED = "selected", NEVER = "never";
    public static final int MIN_WITH_LABELS = 56, MIN_ICONS_ONLY = 40, MAX = 88;
    static final int MIN_TOUCH = 48;
    // Icons alone sit comfortably in a shorter bar; WebNovel's own bar with labels is 64 dp.
    private static final int AUTOMATIC_ICONS_ONLY = 52, COMPACT_ICON_PACK = 56;
    private static int labelId, barId;

    private BottomBarStyle() {}

    public static String labels() {
        if (!PatchSettings.installed("bottom_bar_style")) return ALWAYS;
        String saved = PatchSettings.preferences().getString(LABELS, ALWAYS);
        return SELECTED.equals(saved) || NEVER.equals(saved) ? saved : ALWAYS;
    }

    /** The saved height in dp, or 0 for automatic. */
    public static int savedHeight() {
        return PatchSettings.installed("bottom_bar_style") ? PatchSettings.preferences().getInt(HEIGHT, 0) : 0;
    }

    public static int minimumHeight() {
        if (!NEVER.equals(labels())) return MIN_WITH_LABELS;
        return floating() ? MIN_TOUCH : MIN_ICONS_ONLY;
    }

    /** True when the user enabled the floating bar. The rail and native skins stay stock. */
    public static boolean floating() {
        return PatchSettings.installed("bottom_bar_style") && PatchSettings.preferences().getBoolean(FLOATING, false);
    }

    public static boolean shrinkWhileScrolling() {
        return PatchSettings.installed("bottom_bar_style") && PatchSettings.preferences().getBoolean(SHRINK, true);
    }

    /** Replaces the stock 64 dp bar content height. The app adds the system inset afterward. */
    public static int heightDp(int stockDp) {
        int saved = savedHeight();
        if (saved > 0) return Math.max(minimumHeight(), Math.min(MAX, saved));
        boolean largeText = PatchSettings.context.getResources().getConfiguration().fontScale > 1f;
        if (NEVER.equals(labels())) return AUTOMATIC_ICONS_ONLY;
        return PatchSettings.iconPack() != null && !largeText ? COMPACT_ICON_PACK : stockDp;
    }

    /** Called after a tab changes its selected state. Hides the label as chosen; the side rail keeps its labels. */
    public static void tab(View tab) {
        if (!(tab.getParent() instanceof View) || ((View) tab.getParent()).getId() != barId(tab)) return;
        TextView label = label(tab);
        if (label == null) return;
        applyLabel(tab, label, labels());
        FloatingBar.tabUpdated(tab, label);
    }

    static TextView label(View tab) { return tab.findViewById(id(tab, "tv", false)); }

    static void applyLabel(View tab, TextView label, String mode) {
        boolean shown = ALWAYS.equals(mode) || (SELECTED.equals(mode) && tab.isSelected());
        label.setVisibility(shown ? View.VISIBLE : View.GONE);
        // A hidden label no longer names the tab for TalkBack.
        if (!shown) tab.setContentDescription(label.getText());
    }

    static int barId(View view) { return id(view, "llBottomNav", true); }

    private static int id(View view, String name, boolean bar) {
        int cached = bar ? barId : labelId;
        if (cached != 0) return cached;
        int found = view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
        if (bar) barId = found; else labelId = found;
        return found;
    }
}
