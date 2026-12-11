package app.kaveet.extension.ring;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings("unused")
public final class HideDashboardCardsPatch {

    /**
     * Item classes of the dashboard sections to hide. Camera and other device sections are kept.
     */
    private static final Set<String> HIDDEN_SECTIONS = new HashSet<>(Arrays.asList(
            // Ring's in-app message and announcement cards.
            "com.ringapp.maindashboard.ui.InAppMessagesItem",
            // Shortcut tiles, such as History and What's New.
            "com.ringapp.maindashboard.ui.ShortcutsItem",
            // Promotion cards and their header.
            "com.ringapp.maindashboard.ui.PromotionsHeaderItem",
            "com.ringapp.maindashboard.ui.PromoItem"
    ));

    /**
     * Injection point. Called with the sections the dashboard is about to show, keyed by item class.
     * Hidden sections are replaced with empty lists, which also clears items the dashboard showed before.
     */
    public static Map<Class<?>, List<?>> filterSections(Map<Class<?>, List<?>> sections) {
        Map<Class<?>, List<?>> filtered = null;

        for (Class<?> itemClass : sections.keySet()) {
            if (HIDDEN_SECTIONS.contains(itemClass.getName())) {
                if (filtered == null) filtered = new LinkedHashMap<>(sections);
                filtered.put(itemClass, Collections.emptyList());
            }
        }

        return filtered == null ? sections : filtered;
    }
}
