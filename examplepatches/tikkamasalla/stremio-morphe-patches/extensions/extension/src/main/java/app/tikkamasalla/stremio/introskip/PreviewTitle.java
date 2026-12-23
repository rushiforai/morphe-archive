package app.tikkamasalla.stremio.introskip;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Pure preview-title rule: a chapter is a preview segment only when every
 * part split on {@code & + / , and -} is itself a preview phrase. */
final class PreviewTitle {
    private static final Pattern SPLIT =
            Pattern.compile("\\s*[&+/,]\\s*|\\s+and\\s+|\\s+-\\s+", Pattern.CASE_INSENSITIVE);

    /** Stripped (accent-folded, lowercased) preview phrases. */
    private static final Set<String> PHRASES = new HashSet<String>(Arrays.asList(
            "preview", "next episode preview", "next episode", "next time", "next time on", "next",
            "trailer", "yokoku", "pv", "teaser", "avance", "apercu", "vorschau",
            "prochain episode", "siguiente episodio", "adelanto", "proximo episodio",
            "previa", "prossimo episodio", "prossima puntata", "anteprima",
            "nastepny odcinek", "w nastepnym odcinku",
            "nachste folge", "in der nachsten folge", "zapowiedz"));

    /** Verbatim preview phrases NFD leaves unchanged (Cyrillic, CJK, Korean). */
    private static final Set<String> RAW = new HashSet<String>(Arrays.asList(
            "\u043f\u0440\u0435\u0432\u044c\u044e", "\u0430\u043d\u043e\u043d\u0441",
            "\u0443 \u043d\u0430\u0441\u0442\u0443\u043f\u043d\u043e\u043c\u0443 \u0435\u043f\u0456\u0437\u043e\u0434\u0456",
            "\u043d\u0430\u0441\u0442\u0443\u043f\u043d\u0430 \u0441\u0435\u0440\u0456\u044f",
            "\u0432 \u0441\u043b\u0435\u0434\u0443\u044e\u0449\u0435\u0439 \u0441\u0435\u0440\u0438\u0438",
            "\u0441\u043b\u0435\u0434\u0443\u044e\u0449\u0430\u044f \u0441\u0435\u0440\u0438\u044f",
            "\u6b21\u56de\u4e88\u544a", "\u6b21\u56de", "\u4e88\u544a",
            "\u4e0b\u96c6\u9884\u544a", "\u4e0b\u96c6\u9810\u544a",
            "\uc608\uace0", "\ub2e4\uc74c \uc608\uace0", "\ub2e4\uc74c \uc774\uc57c\uae30"));

    static boolean isPurePreviewTitle(String title) {
        if (title == null) return false;
        String[] parts = SPLIT.split(title);
        if (parts.length == 0) return false;
        for (String part : parts) {
            String raw = part == null ? "" : part.trim().toLowerCase(Locale.ROOT);
            if (raw.isEmpty()) return false;
            if (RAW.contains(raw)) continue;
            if (PHRASES.contains(norm(part))) continue;
            return false;
        }
        return true;
    }

    static String norm(String value) {
        if (value == null) return "";
        String s = value.toLowerCase(Locale.ROOT).replace("\u2019", "").replace("'", "");
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        s = s.replaceAll("[^\\p{L}\\p{N}]+", " ").trim().replaceAll(" +", " ");
        return s;
    }
}
