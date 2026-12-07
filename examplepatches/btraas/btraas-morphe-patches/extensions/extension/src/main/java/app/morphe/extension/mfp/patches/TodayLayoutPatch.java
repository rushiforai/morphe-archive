package app.morphe.extension.mfp.patches;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.shared.Logger;

@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class TodayLayoutPatch {

    /**
     * Today screen sections, keyed by the section id the app uses, in the app's default order.
     * Values are the names shown in Morphe settings.
     */
    public static final Map<String, String> SECTIONS = new LinkedHashMap<>();

    static {
        SECTIONS.put("Week Progress", "Week");
        SECTIONS.put("Macro Nutrients Visualization", "Calories & macros");
        SECTIONS.put("Up Next", "Up next");
        SECTIONS.put("Meal Tiles", "Meals");
        SECTIONS.put("Healthy Habits", "Healthy habits");
        SECTIONS.put("Intermittent Fasting", "Intermittent fasting");
        SECTIONS.put("Medication Section", "Medication");
        SECTIONS.put("Last Weight Entry", "Weight");
        SECTIONS.put("Weight Log Wednesday", "Weight log reminder");
        SECTIONS.put("Notes", "Notes");
        SECTIONS.put("Google Fit Migration", "Google Fit migration");
    }

    private static final String SEPARATOR = ",";

    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static Set<String> getHiddenSections() {
        return new HashSet<>(split(Settings.TODAY_HIDDEN_SECTIONS.get()));
    }

    public static void setSectionHidden(String id, boolean hidden) {
        Set<String> set = getHiddenSections();
        if (hidden) set.add(id); else set.remove(id);
        Settings.TODAY_HIDDEN_SECTIONS.save(String.join(SEPARATOR, set));
    }

    /**
     * @return All section ids in the user's order. Sections missing from the saved order are
     * appended in their default position.
     */
    public static List<String> getSectionOrder() {
        List<String> order = new ArrayList<>();
        for (String id : split(Settings.TODAY_SECTION_ORDER.get())) {
            if (SECTIONS.containsKey(id) && !order.contains(id)) order.add(id);
        }
        for (String id : SECTIONS.keySet()) {
            if (!order.contains(id)) order.add(id);
        }
        return order;
    }

    public static void setSectionOrder(List<String> order) {
        Settings.TODAY_SECTION_ORDER.save(String.join(SEPARATOR, order));
    }

    public static void resetLayout() {
        Settings.TODAY_SECTION_ORDER.resetToDefault();
        Settings.TODAY_HIDDEN_SECTIONS.resetToDefault();
    }

    private static List<String> split(String value) {
        if (value == null || value.isEmpty()) return Collections.emptyList();
        return Arrays.asList(value.split(SEPARATOR));
    }

    private static Field idField;

    private static String getSectionId(Object section) {
        try {
            if (idField == null) {
                for (Field field : section.getClass().getDeclaredFields()) {
                    if (field.getType() == String.class && !Modifier.isStatic(field.getModifiers())) {
                        field.setAccessible(true);
                        idField = field;
                        break;
                    }
                }
            }
            return idField == null ? null : (String) idField.get(section);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Injection point. Called with the list of Today screen sections before it is shown.
     */
    public static List customizeSections(List sections) {
        if (sections == null || sections.isEmpty()) return sections;
        try {
            Set<String> hidden = getHiddenSections();
            List<String> order = getSectionOrder();

            List<Object> known = new ArrayList<>();
            List<Object> result = new ArrayList<>();
            for (Object section : sections) {
                String id = getSectionId(section);
                if (id != null && hidden.contains(id)) continue;
                if (id != null && SECTIONS.containsKey(id)) known.add(section);
            }
            known.sort((a, b) -> Integer.compare(
                    order.indexOf(getSectionId(a)), order.indexOf(getSectionId(b))));

            // Sections Morphe does not know keep their slot, known sections fill
            // the known slots in the user's order.
            int knownIndex = 0;
            for (Object section : sections) {
                String id = getSectionId(section);
                if (id != null && hidden.contains(id)) continue;
                if (id != null && SECTIONS.containsKey(id)) {
                    result.add(known.get(knownIndex++));
                } else {
                    result.add(section);
                }
            }
            return result;
        } catch (Exception ex) {
            Logger.printException(() -> "customizeSections failure", ex);
            return sections;
        }
    }
}
