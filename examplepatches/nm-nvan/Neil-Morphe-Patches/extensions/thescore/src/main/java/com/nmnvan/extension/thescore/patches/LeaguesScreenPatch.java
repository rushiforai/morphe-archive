package com.nmnvan.extension.thescore.patches;

import com.nmnvan.extension.thescore.Utils;
import com.nmnvan.extension.thescore.settings.Settings;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public final class LeaguesScreenPatch {

    /** Ids of the league picker's sections. The others are "my_leagues" and "all_leagues". */
    private static final String SPOTLIGHT = "spotlight";
    private static final String TOP_LEAGUES = "top_leagues";

    /**
     * Replaced by the patch to return true when the patch is applied.
     */
    public static boolean isPatchIncluded() {
        return false;
    }

    /**
     * Injection point: start of the old league picker's Spotlight section builder.
     */
    public static boolean hideSpotlight() {
        return Settings.HIDE_SPOTLIGHT.get();
    }

    /**
     * Injection point: the league picker's finished section list, just before it is shown.
     * <p>
     * Only the displayed list is filtered. The app also uses the Top Leagues data to order
     * leagues elsewhere, so the data itself is left alone.
     */
    public static List<?> filterSections(List<?> sections) {
        if (sections == null || sections.isEmpty()) return sections;
        try {
            boolean hideSpotlight = Settings.HIDE_SPOTLIGHT.get();
            boolean hideTopLeagues = Settings.HIDE_TOP_LEAGUES.get();
            if (!hideSpotlight && !hideTopLeagues) return sections;

            ArrayList<Object> kept = new ArrayList<>(sections.size());
            for (Object section : sections) {
                Object id = section.getClass().getMethod("getId").invoke(section);
                boolean hidden = (hideSpotlight && SPOTLIGHT.equals(id))
                        || (hideTopLeagues && TOP_LEAGUES.equals(id));
                if (!hidden) kept.add(section);
            }
            return kept;
        } catch (Exception ex) {
            Utils.logException("filterSections failure", ex);
            return sections;
        }
    }
}
