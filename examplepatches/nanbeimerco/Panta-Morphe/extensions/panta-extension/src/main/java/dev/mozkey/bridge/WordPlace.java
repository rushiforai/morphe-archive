package dev.mozkey.bridge;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A word registered from a segment (WordOffer), and what else the segment held: 票転換を, registered
 * as ひょうてんかん, leaves を in the sentence behind the word. Plain Java.
 */
final class WordPlace {
    /** Particles that end a segment, the longer ones first. */
    private static final String[] PARTICLES = {
        "からは", "までは", "よりは", "からの", "までの", "にも", "には", "では", "とは", "への", "での", "との",
        "から", "まで", "より", "だけ", "など", "って", "を", "は", "が", "に", "へ", "と", "で", "も", "の", "や"};

    private WordPlace() {}

    /**
     * Letters that read as Japanese up to a capital: {reading, the letters after it}
     * (dorumagedonnX: どるまげどん, X); null for any other. [kana] gives a reading, or null.
     */
    static String[] head(String raw, Function<String, String> kana) {
        for (int i = 0; i < raw.length(); i++) if (!letter(raw.charAt(i))) return null;
        int cut = 2;
        while (cut < raw.length() && !upper(raw.charAt(cut))) cut++;
        if (cut >= raw.length()) return null;
        String k = kana.apply(raw.substring(0, cut));
        return k == null || k.length() < 2 ? null : new String[] {k, raw.substring(cut)};
    }

    /** A segment's reading in hiragana, letters at its end kept (どるまげどんX); "" if it has none. */
    static String reading(String key, Function<String, String> kana) {
        String r = WordMaker.hiragana(key);
        String k = r.substring(0, r.length() - lettersAtEnd(r));
        if (!k.isEmpty()) return WordMaker.allHiragana(k) ? r : "";
        if (r.isEmpty()) return "";
        String all = kana.apply(r);
        if (all != null) return all;
        String[] h = head(r, kana);
        return h == null ? "" : h[0] + h[1];
    }

    /** [reading] without the letters at its end: what the reading's field begins with. */
    static String kana(String reading) {
        return reading.substring(0, reading.length() - lettersAtEnd(reading));
    }

    /**
     * The particle left out of the fields, "" for none: the one [grammar] tells (木を: を, 又は:
     * none; MozkeyBridge.wordPart). Null, a word put together by hand, which the conversion does
     * not know: a particle's letters behind two or more characters (九紋竜は: は).
     */
    static String particle(String value, String full, String grammar) {
        String r = kana(full), v = word(value, full);
        if (grammar != null) return ends(v, r, grammar) ? grammar : "";
        for (String p : PARTICLES) {
            if (!ends(v, r, p) || v.length() < p.length() + 2) continue;
            char last = v.charAt(v.length() - p.length() - 1);
            return last >= '\u3041' && last <= '\u309F' ? "" : p;  // maybe a part of the word (食べに)
        }
        return "";
    }

    /** What the fields begin with: the segment's word and its reading, without [particle] and
     *  without letters at the end. */
    static String[] start(String value, String full, String particle) {
        String r = kana(full), v = word(value, full);
        return new String[] {v.substring(0, v.length() - particle.length()),
            r.substring(0, r.length() - particle.length())};
    }

    /** [value] without the letters its reading ends with (ドルマゲドンX: ドルマゲドン). */
    private static String word(String value, String full) {
        String letters = full.substring(kana(full).length());
        return !letters.isEmpty() && value.endsWith(letters)
            ? value.substring(0, value.length() - letters.length()) : value;
    }

    private static boolean ends(String v, String r, String p) {
        return !p.isEmpty() && v.length() > p.length() && r.length() > p.length()
            && v.endsWith(p) && r.endsWith(p);
    }

    /** What stays before and behind [word], in readings; [particle] was not in the fields. */
    static String[] around(String value, String full, String particle, String reading, String word) {
        if (full.isEmpty() || reading.isEmpty()) return new String[] {"", ""};
        int at = full.startsWith(reading) ? 0
            : full.endsWith(reading) ? full.length() - reading.length() : full.indexOf(reading);
        if (at >= 0) return new String[] {full.substring(0, at), full.substring(at + reading.length())};
        // The reading itself was corrected: only what surely is not of the word stays, letters and
        // the particle that was not in the fields. One that stood in them was the user's to change.
        String letters = full.substring(kana(full).length());
        if (!letters.isEmpty() && !value.endsWith(letters)) letters = "";
        boolean typed = reading.startsWith(kana(full)) || (reading.endsWith(particle) && word.endsWith(particle));
        return new String[] {"", (typed ? "" : particle) + letters};
    }

    /** The segment ends like a particle, and the sentence will not with [word] there: to be shown. */
    static boolean loses(String value, String full, String word) {
        String r = kana(full), v = word(value, full);
        for (String p : PARTICLES) if (ends(v, r, p)) return !word.endsWith(p);
        return false;
    }

    /**
     * The segment's place in the sentence once [word] is registered as [reading], as the engine
     * takes it (mozcjni.cc StashGive): "K TAB reading TAB value" as given, "A TAB reading" converted.
     */
    static String spec(String value, String full, String particle, String reading, String word) {
        String[] a = around(value, full, particle, reading, word);
        List<String> lines = new ArrayList<>();
        if (!a[0].isEmpty()) {
            lines.add(value.startsWith(a[0]) ? "K\t" + a[0] + "\t" + a[0] : "A\t" + a[0]);
        }
        lines.add("K\t" + reading + "\t" + word);
        String right = kana(a[1]), letters = a[1].substring(right.length());
        if (!right.isEmpty()) {
            boolean same = value.endsWith(right + letters);
            lines.add(same ? "K\t" + right + "\t" + right : "A\t" + right);
        }
        if (!letters.isEmpty()) lines.add("K\t" + letters + "\t" + letters);
        return String.join("\n", lines);
    }

    private static int lettersAtEnd(String s) {
        int n = 0;
        while (n < s.length() && letter(s.charAt(s.length() - 1 - n))) n++;
        return n;
    }

    private static boolean letter(char c) {
        return upper(c) || (c >= 'a' && c <= 'z');
    }

    private static boolean upper(char c) {
        return c >= 'A' && c <= 'Z';
    }
}
