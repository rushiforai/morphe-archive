package app.template.extension.hevalcontrols;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Search over the Patch settings rows (2026-12-19). Every word of the query must start a word of the
 * row's title, choice options, description, section, group, keywords or a built-in synonym
 * ("ads" finds promotions, "oled" finds AMOLED black). Results are ranked: title words first, then
 * keywords and options, then the rest. Plain Java for JVM tests.
 */
public final class SettingsSearch {
    private SettingsSearch() { }

    /** Words a user may type for something the rows call differently (both directions are not needed). */
    private static final Map<String, String> SYNONYMS = new HashMap<>();

    static {
        SYNONYMS.put("ad", "promotions promo advertising");
        SYNONYMS.put("ads", "promotions promo advertising");
        SYNONYMS.put("advert", "promotions promo");
        SYNONYMS.put("popup", "pop-up pop-ups");
        SYNONYMS.put("gambling", "betting odds");
        SYNONYMS.put("bet", "betting odds");
        SYNONYMS.put("oled", "amoled black dark");
        SYNONYMS.put("dark", "amoled black theme");
        SYNONYMS.put("black", "amoled dark");
        SYNONYMS.put("night", "dark amoled theme");
        SYNONYMS.put("notification", "alerts alert push");
        SYNONYMS.put("push", "alerts notifications");
        SYNONYMS.put("nav", "navigation bar tabs");
        SYNONYMS.put("bottom", "navigation bar tabs");
        SYNONYMS.put("clock", "24-hour time");
        SYNONYMS.put("time", "24-hour date clock");
        SYNONYMS.put("score", "spoiler spoilers");
        SYNONYMS.put("result", "spoiler scores");
        SYNONYMS.put("blur", "glass frosted");
        SYNONYMS.put("transparent", "glass frosted");
        SYNONYMS.put("speed", "animation animations performance");
        SYNONYMS.put("battery", "performance animation refresh");
        SYNONYMS.put("tracking", "privacy analytics telemetry");
        SYNONYMS.put("browser", "links external");
        SYNONYMS.put("font", "typeface text");
    }

    /** One result: the row and how well it matched (higher first). */
    public static final class Hit {
        public final SettingsLayout.Item item;
        public final int score;

        Hit(SettingsLayout.Item item, int score) {
            this.item = item;
            this.score = score;
        }
    }

    /** Matching rows of {@code layout}, best first; empty for a blank query. */
    public static List<Hit> search(SettingsLayout layout, String query) {
        List<String> words = words(query);
        List<Hit> hits = new ArrayList<>();
        if (words.isEmpty()) return hits;
        for (SettingsLayout.Item item : layout.items) {
            int score = score(item, words);
            if (score > 0) hits.add(new Hit(item, score));
        }
        // Stable: equal scores keep screen order.
        Collections.sort(hits, new Comparator<Hit>() {
            @Override
            public int compare(Hit a, Hit b) {
                return Integer.compare(b.score, a.score);
            }
        });
        return hits;
    }

    /** 0 when a query word matches nothing; otherwise the summed weight of where each word matched. */
    static int score(SettingsLayout.Item item, List<String> query) {
        StringBuilder options = new StringBuilder();
        StringBuilder keywords = new StringBuilder();
        StringBuilder rest = new StringBuilder(item.section).append(' ').append(item.group.title);
        for (Feature option : item.options) {
            if (item.type == SettingsLayout.Item.CHOICE || item.type == SettingsLayout.Item.CHECKLIST
                    || option == item.only()) options.append(' ').append(option.name);
            keywords.append(' ').append(option.keywords);
            rest.append(' ').append(option.description);
        }
        List<String> title = words(item.title);
        List<String> middle = words(options + " " + keywords);
        List<String> other = words(rest.toString());
        List<String> synonyms = new ArrayList<>();
        int total = 0;
        for (String word : query) {
            int best = 0;
            if (startsAny(title, word)) best = 10;
            else if (startsAny(middle, word)) best = 6;
            else if (startsAny(other, word)) best = 3;
            else {
                String alias = aliases(word);
                if (!alias.isEmpty()) {
                    synonyms.clear();
                    synonyms.addAll(words(alias));
                    for (String synonym : synonyms) {
                        if (startsAny(title, synonym) || startsAny(middle, synonym)) best = Math.max(best, 4);
                        else if (startsAny(other, synonym)) best = Math.max(best, 2);
                    }
                }
            }
            if (best == 0) return 0;
            total += best;
        }
        return total;
    }

    /**
     * The synonyms of {@code word}, also while it is still being typed ("notif") or with an ending
     * ("notifications"). Words under four letters only match whole: "bet" must not bring up "better".
     */
    private static String aliases(String word) {
        String exact = SYNONYMS.get(word);
        if (exact != null) return exact;
        StringBuilder found = new StringBuilder();
        if (word.length() < 4) return "";
        for (Map.Entry<String, String> entry : SYNONYMS.entrySet()) {
            String known = entry.getKey();
            if (known.startsWith(word) || (known.length() >= 4 && word.startsWith(known))) found.append(' ').append(entry.getValue());
        }
        return found.toString();
    }

    private static boolean startsAny(List<String> words, String prefix) {
        for (String word : words) if (word.startsWith(prefix)) return true;
        return false;
    }

    /** Lower-case words without accents; "pop-up" stays one word and also gives "pop" and "up". */
    static List<String> words(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
        for (String raw : plain.split("[^\\p{L}\\p{N}-]+")) {
            if (raw.isEmpty()) continue;
            String word = raw.replaceAll("^-+|-+$", "");
            if (word.isEmpty()) continue;
            out.add(word);
            if (word.indexOf('-') > 0) {
                for (String part : word.split("-+")) if (!part.isEmpty()) out.add(part);
                out.add(word.replace("-", ""));
            }
        }
        return out;
    }
}
