package dev.jason.gboardpatches.extension.advancedvoice;

import java.text.Collator;
import java.util.*;

public final class GboardOfflineSpeechLanguageFormatter {
    private GboardOfflineSpeechLanguageFormatter() {}

    public static List<String> format(List<String> tags, Locale displayLocale) {
        if (tags == null || tags.isEmpty()) return Collections.emptyList();
        Locale safe = displayLocale == null ? Locale.getDefault() : displayLocale;
        Set<String> names = new LinkedHashSet<>();
        for (String tag : tags) {
            if (tag == null || tag.trim().isEmpty()) continue;
            Locale loc = Locale.forLanguageTag(tag.trim());
            String d = loc.getLanguage().isEmpty() || "und".equals(loc.getLanguage()) ? null : loc.getDisplayName(safe);
            if (d != null && !d.trim().isEmpty()) names.add(d.trim());
        }
        if (names.isEmpty()) return Collections.emptyList();
        List<String> sorted = new ArrayList<>(names);
        Collections.sort(sorted, Collator.getInstance(safe));
        return Collections.unmodifiableList(sorted);
    }
}
