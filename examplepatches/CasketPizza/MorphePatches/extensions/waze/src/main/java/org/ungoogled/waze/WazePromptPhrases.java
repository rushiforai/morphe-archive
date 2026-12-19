package org.ungoogled.waze;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Keep the original preference for the first phrase, including on upgrades. */
final class WazePromptPhrases {
    private WazePromptPhrases() {}

    static List<String> load(SharedPreferences prefs, String id) {
        List<String> phrases = new ArrayList<>();
        String first = prefs.getString(id, "");
        if (first.isEmpty()) return phrases;
        phrases.add(first);
        String prefix = "phrase:" + id + ":";
        for (int i = 1; prefs.contains(prefix + i); i++) {
            String text = prefs.getString(prefix + i, "");
            if (!text.isEmpty()) phrases.add(text);
        }
        return phrases;
    }

    static void save(SharedPreferences prefs, SharedPreferences.Editor edit, String id, List<String> phrases) {
        if (phrases.isEmpty()) edit.remove(id);
        else edit.putString(id, phrases.get(0));
        String prefix = "phrase:" + id + ":";
        int i = 1;
        for (; i < phrases.size(); i++) edit.putString(prefix + i, phrases.get(i));
        for (; prefs.contains(prefix + i); i++) edit.remove(prefix + i);
    }

    static String pick(List<String> phrases) {
        return phrases.isEmpty() ? "" : phrases.get(ThreadLocalRandom.current().nextInt(phrases.size()));
    }
}
