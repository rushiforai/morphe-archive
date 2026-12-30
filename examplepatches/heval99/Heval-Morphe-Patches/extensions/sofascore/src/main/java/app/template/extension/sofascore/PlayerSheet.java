package app.template.extension.sofascore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide player sheet sections" (2026-12-24, all off by default): the graphics in the sheet that opens when a player is
 * tapped on a match page. The sheet draws one item per section and no separators between them, so a section can be left
 * out of its list; the statistics always stay.
 */
@SuppressWarnings("unused")
public final class PlayerSheet {
    static final String ID_PREFIX = "sofascore.sheet_hide_";

    private PlayerSheet() {
    }

    /**
     * The app's section classes, "feature id without its prefix, TAB, class name" lines. The patch rewrites this method
     * to return the classes it found at patch time; the source version is empty.
     */
    public static String classes() {
        return "";
    }

    /** Patched into the constructor of the sheet's state: its sections without the hidden ones. */
    public static List<?> keep(List<?> sections) {
        try {
            Set<String> hidden = null;
            for (String line : classes().split("\n")) {
                int tab = line.indexOf('\t');
                if (tab < 0 || !HevalSettings.isEnabled(ID_PREFIX + line.substring(0, tab))) continue;
                if (hidden == null) hidden = new HashSet<>();
                hidden.add(line.substring(tab + 1));
            }
            return hidden == null ? sections : without(sections, hidden);
        } catch (Throwable failure) {
            for (String line : classes().split("\n")) {
                if (line.indexOf('\t') > 0) HevalSettings.reportFailure(ID_PREFIX + line.substring(0, line.indexOf('\t')), failure);
            }
            return sections;
        }
    }

    /** {@code sections} without those of the {@code hidden} classes; unchanged when that would leave an empty sheet. */
    static List<?> without(List<?> sections, Set<String> hidden) {
        List<Object> kept = new ArrayList<>(sections.size());
        for (Object section : sections) if (section == null || !hidden.contains(section.getClass().getName())) kept.add(section);
        return kept.isEmpty() || kept.size() == sections.size() ? sections : kept;
    }
}
