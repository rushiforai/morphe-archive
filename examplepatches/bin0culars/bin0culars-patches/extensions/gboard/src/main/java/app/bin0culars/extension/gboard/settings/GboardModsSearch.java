package app.bin0culars.extension.gboard.settings;

import android.content.Context;
import app.bin0culars.extension.gboard.settings.GboardMods.SettingEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class GboardModsSearch {

    private GboardModsSearch() {
    }

    static List<SettingEntry> filterEntries(Context context, String query) {
        String trimmed = query != null ? query.trim() : "";
        if (trimmed.isEmpty()) {
            return new ArrayList<>();
        }
        String[] words = trimmed.toLowerCase(Locale.ROOT).split("\\s+");
        List<SettingEntry> allEntries = GboardMods.getEntries();
        List<SettingEntry> results = new ArrayList<>();
        for (String sectionId : GboardMods.getOrderedSections()) {
            String sectionTitle = GboardMods.getString(context, "bin0culars_gboard_section_" + sectionId)
                    .toLowerCase(Locale.ROOT);
            for (SettingEntry entry : allEntries) {
                if (sectionId.equals(entry.sectionId) && matchesWords(context, entry, sectionTitle, words)) {
                    results.add(entry);
                }
            }
        }
        return results;
    }

    private static boolean matchesWords(
            Context context,
            SettingEntry entry,
            String sectionTitleLower,
            String[] words) {
        String title = GboardMods.getString(context, "bin0culars_gboard_" + entry.key + "_title");
        if (title.isEmpty()) {
            title = entry.key;
        }
        String titleLower = title.toLowerCase(Locale.ROOT);
        String summaryLower = GboardMods.getString(context, "bin0culars_gboard_" + entry.key + "_summary")
                .toLowerCase(Locale.ROOT);
        String aiHintLower = GboardMods.getString(context, "bin0culars_gboard_" + entry.key + "_ai_hint")
                .toLowerCase(Locale.ROOT);

        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            boolean matched = titleLower.contains(word)
                    || summaryLower.contains(word)
                    || aiHintLower.contains(word)
                    || sectionTitleLower.contains(word);
            if (!matched) {
                return false;
            }
        }
        return true;
    }
}
