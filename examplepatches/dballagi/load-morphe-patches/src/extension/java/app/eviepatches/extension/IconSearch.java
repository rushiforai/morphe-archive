package app.eviepatches.extension;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;

public final class IconSearch {
    private IconSearch() {}

    public static List<String> query(String query, List<String> icons) {
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) return new ArrayList<>(icons);
        String[] words = normalized.split("\\s+");
        List<String> result = new ArrayList<>();
        for (String icon : icons) {
            String name = icon.toLowerCase(Locale.ROOT);
            boolean matches = true;
            for (String word : words) {
                if (!name.contains(word)) {
                    matches = false;
                    break;
                }
            }
            if (matches) result.add(icon);
        }
        return result;
    }

    public static <T> Map<T, List<String>> grouped(String query, Map<T, List<String>> packs) {
        Map<T, List<String>> result = new LinkedHashMap<>();
        for (Map.Entry<T, List<String>> pack : packs.entrySet()) {
            List<String> matches = query(query, pack.getValue());
            if (!matches.isEmpty()) result.put(pack.getKey(), matches);
        }
        return result;
    }
}
