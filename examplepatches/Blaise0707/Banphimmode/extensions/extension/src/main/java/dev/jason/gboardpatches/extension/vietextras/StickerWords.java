package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Words that stand for stickers, given to them on the management screen. */
final class StickerWords {
    private static final int MOST_WORDS = 10;
    private static final int LONGEST = 30;

    /** Which stickers a word has. Null after a change. */
    private static Map<String, List<String>> index;

    private StickerWords() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("viet_extras_sticker_words", Context.MODE_PRIVATE);
    }

    /** As the user wrote them: "haha, buồn cười". */
    static String get(Context context, String id) {
        return prefs(context).getString(id, "");
    }

    static synchronized void set(Context context, String id, String words) {
        List<String> clean = split(words);
        SharedPreferences.Editor editor = prefs(context).edit();
        if (clean.isEmpty()) editor.remove(id);
        else editor.putString(id, String.join(", ", clean));
        editor.apply();
        index = null;
    }

    static List<String> split(String words) {
        List<String> result = new ArrayList<>();
        for (String word : words.split("[,;\n]")) {
            String clean = ExtrasSettings.normalize(word.trim().replaceAll("\\s+", " "));
            if (clean.length() > 1 && clean.length() <= LONGEST && !result.contains(clean)
                    && result.size() < MOST_WORDS) {
                result.add(clean);
            }
        }
        return result;
    }

    static int count(Context context) {
        return index(context).size();
    }

    private static synchronized Map<String, List<String>> index(Context context) {
        if (index == null) {
            Map<String, List<String>> made = new HashMap<>();
            for (Map.Entry<String, ?> entry : prefs(context).getAll().entrySet()) {
                for (String word : split(String.valueOf(entry.getValue()))) {
                    made.computeIfAbsent(word, w -> new ArrayList<>()).add(entry.getKey());
                }
            }
            index = made;
        }
        return index;
    }

    /** The longest of these words that the text ends with, or null. */
    static String find(Context context, String text) {
        return find(index(context).keySet(), text);
    }

    static String find(Iterable<String> words, String text) {
        String end = ExtrasSettings.normalize(text);
        if (end.endsWith(" ")) end = end.substring(0, end.length() - 1);
        String best = null;
        for (String word : words) {
            if (best != null && word.length() <= best.length() || !end.endsWith(word)) continue;
            int start = end.length() - word.length();
            // "haha" is in "hahaha", but that is another word.
            if (start > 0 && Character.isLetterOrDigit(end.charAt(start - 1))
                    && Character.isLetterOrDigit(word.charAt(0))) {
                continue;
            }
            best = word;
        }
        return best;
    }

    /** How much of the end of the text this word and the space after it are. */
    static int length(String text, String word) {
        int end = text.endsWith(" ") ? text.length() - 1 : text.length();
        int start = end;
        // Counted in the text itself, which can be written with separate marks.
        while (start > 0
                && !ExtrasSettings.normalize(text.substring(start, end)).equals(word)) {
            start--;
        }
        return text.length() - start;
    }

    /** Most recently used first. */
    static List<String> stickers(Context context, String word) {
        List<String> having = index(context).get(word);
        List<String> result = new ArrayList<>();
        if (having == null) return result;
        for (String id : StickerStore.list(context)) if (having.contains(id)) result.add(id);
        return result;
    }
}
