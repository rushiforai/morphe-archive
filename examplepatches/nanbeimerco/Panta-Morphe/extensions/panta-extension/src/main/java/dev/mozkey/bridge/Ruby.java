package dev.mozkey.bridge;

import java.util.ArrayList;
import java.util.List;

/** Readings put over the text they are for. Plain Java: the tests run it off the phone. */
final class Ruby {
    private Ruby() {}

    static int fold(int c) {
        return c >= 0x30A1 && c <= 0x30F6 ? c - 0x60 : c;  // katakana -> hiragana
    }

    static String sub(int[] cps, int from, int to) {
        return new String(cps, from, Math.max(0, to - from));
    }

    static boolean isKana(int c) {
        int f = fold(c);
        return (f >= 0x3041 && f <= 0x3096) || c == 0x30FC;  // hiragana, katakana, ー
    }

    /**
     * Splits a segment into {base, ruby} parts. Kana in the segment match the reading as they
     * are, so each kanji run gets just its own reading: 良い天気を -> 良(い) い 天気(てんき) を.
     * When the reading cannot be matched that way, the kana at both ends are still kept apart.
     */
    static List<String[]> parts(String value, String reading) {
        int[] v = value.codePoints().toArray();
        int[] k = reading.codePoints().toArray();
        List<String[]> runs = new ArrayList<>();  // {text, "1" if kana}
        StringBuilder regex = new StringBuilder("^");
        int i = 0;
        while (i < v.length) {
            boolean kana = isKana(v[i]);
            int j = i;
            while (j < v.length && isKana(v[j]) == kana) j++;
            String text = sub(v, i, j);
            runs.add(new String[] {text, kana ? "1" : "0"});
            if (kana) {
                StringBuilder folded = new StringBuilder();
                for (int c : text.codePoints().toArray()) folded.appendCodePoint(fold(c));
                regex.append(java.util.regex.Pattern.quote(folded.toString()));
            } else {
                regex.append("(.+?)");
            }
            i = j;
        }
        regex.append("$");
        StringBuilder foldedReading = new StringBuilder();
        for (int c : k) foldedReading.appendCodePoint(fold(c));
        List<String[]> parts = new ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex.toString())
            .matcher(foldedReading.toString());
        if (m.matches()) {
            int g = 1;
            for (String[] run : runs) {
                if (run[1].equals("1")) {
                    parts.add(new String[] {run[0], ""});
                } else {
                    String r = m.group(g++);
                    parts.add(new String[] {run[0], r.equals(run[0]) ? "" : r});  // iPhone: no ruby
                }
            }
            return parts;
        }
        // Fallback: kana at both ends match the reading; the rest gets the rest of it.
        int n = Math.min(v.length, k.length);
        int p = 0;
        while (p < n && fold(v[p]) == fold(k[p])) p++;
        int q = 0;
        if (!(p == v.length && p == k.length)) {
            while (q < n - p && fold(v[v.length - 1 - q]) == fold(k[k.length - 1 - q])) q++;
        }
        if (p + q >= v.length) {
            parts.add(new String[] {value, ""});
            return parts;
        }
        if (p > 0) parts.add(new String[] {sub(v, 0, p), ""});
        parts.add(new String[] {sub(v, p, v.length - q), sub(k, p, k.length - q)});
        if (q > 0) parts.add(new String[] {sub(v, v.length - q, v.length), ""});
        return parts;
    }
}
