package dev.jason.gboardpatches.extension.settings.search;

import java.text.Normalizer;
import java.util.*;

public final class GboardSettingsSearchMatcher {
    static final int EXACT = 1000, PREFIX = 900, SUBSTRING = 800, WORD_START_BONUS = 50, SUBSEQUENCE = 500, TYPO = 400, SUMMARY = 300;
    private static final int SUBSEQUENCE_FLOOR = TYPO + 1, CONSECUTIVE_BONUS = 20, MAX_CONSECUTIVE_BONUS = 150, GAP_PENALTY = 10;
    private GboardSettingsSearchMatcher() { }

    public static final class Text {
        final String normalized; final boolean[] wordStarts; final List<String> latinWords;
        private Text(String n, boolean[] ws, List<String> lw) { normalized = n; wordStarts = ws; latinWords = lw; }
        public boolean isEmpty() { return normalized.isEmpty(); }
    }

    public static Text prepare(String raw) {
        String folded = fold(raw); StringBuilder norm = new StringBuilder(folded.length()), word = new StringBuilder();
        List<Boolean> starts = new ArrayList<>(folded.length()); List<String> latinWords = new ArrayList<>();
        boolean prevLatin = false, prevSkipped = true;
        for (int i = 0; i < folded.length(); i++) {
            char ch = folded.charAt(i);
            if (!Character.isLetterOrDigit(ch)) { prevSkipped = true; flushWord(word, latinWords); continue; }
            boolean latin = !isIdeographic(ch), start = norm.length() == 0 || (latin && (prevSkipped || !prevLatin));
            if (!latin || start) flushWord(word, latinWords);
            if (latin) word.append(ch);
            norm.append(ch); starts.add(start); prevLatin = latin; prevSkipped = false;
        }
        flushWord(word, latinWords);
        boolean[] ws = new boolean[starts.size()]; for (int i = 0; i < ws.length; i++) ws[i] = starts.get(i);
        return new Text(norm.toString(), ws, Collections.unmodifiableList(latinWords));
    }

    public static List<String> terms(String query) {
        List<String> terms = new ArrayList<>(); if (query == null) return terms;
        for (String p : fold(query).trim().split("\\s+")) { String t = prepare(p).normalized; if (!t.isEmpty()) terms.add(t); }
        return terms;
    }

    public static int scoreTitle(String term, Text title) {
        if (term.isEmpty() || title == null || title.isEmpty()) return 0;
        String text = title.normalized;
        if (text.equals(term)) return EXACT; if (text.startsWith(term)) return PREFIX;
        int sub = substringScore(term, title); if (sub > 0 || term.length() < 2) return Math.max(0, sub);
        int seq = subsequenceScore(term, title); return seq > 0 ? seq : typoScore(term, title);
    }

    public static int scoreSummary(String term, Text summary) {
        return term.length() >= 2 && summary != null && !summary.isEmpty() && summary.normalized.contains(term) ? SUMMARY : 0;
    }

    private static int substringScore(String term, Text title) {
        String text = title.normalized; int idx = text.indexOf(term); if (idx < 0) return 0;
        for (; idx >= 0; idx = text.indexOf(term, idx + 1)) if (title.wordStarts[idx]) return SUBSTRING + WORD_START_BONUS;
        return SUBSTRING;
    }

    private static int subsequenceScore(String term, Text title) {
        String text = title.normalized; int best = 0;
        for (int start = text.indexOf(term.charAt(0)); start >= 0; start = text.indexOf(term.charAt(0), start + 1)) {
            int matched = 1, last = start, pen = 0, consec = 0;
            for (int i = start + 1; i < text.length() && matched < term.length(); i++) {
                if (text.charAt(i) != term.charAt(matched)) continue;
                if (i == last + 1) consec++; else if (!title.wordStarts[i]) pen += i - last - 1;
                last = i; matched++;
            }
            if (matched < term.length() || pen > term.length()) continue;
            int sc = SUBSEQUENCE + Math.min(MAX_CONSECUTIVE_BONUS, consec * CONSECUTIVE_BONUS) + (title.wordStarts[start] ? WORD_START_BONUS : 0) - pen * GAP_PENALTY;
            best = Math.max(best, Math.max(SUBSEQUENCE_FLOOR, sc));
        }
        return best;
    }

    private static int typoScore(String term, Text title) {
        if (term.length() < 4 || !isLatin(term)) return 0;
        int allowed = term.length() >= 8 ? 2 : 1;
        for (String w : title.latinWords) {
            if (Math.abs(w.length() - term.length()) <= allowed && editDistance(term, w, allowed) <= allowed) return TYPO;
            for (int len = term.length() - allowed; len <= term.length() + allowed; len++) {
                if (len > 0 && len < w.length() && editDistance(term, w.substring(0, len), allowed) <= allowed) return TYPO;
            }
        }
        return 0;
    }

    static int editDistance(String a, String b, int limit) {
        int rows = a.length() + 1, cols = b.length() + 1; int[][] d = new int[rows][cols];
        for (int r = 0; r < rows; r++) d[r][0] = r;
        for (int c = 0; c < cols; c++) d[0][c] = c;
        for (int r = 1; r < rows; r++) {
            int rowMin = Integer.MAX_VALUE;
            for (int c = 1; c < cols; c++) {
                int v = Math.min(Math.min(d[r - 1][c] + 1, d[r][c - 1] + 1), d[r - 1][c - 1] + (a.charAt(r - 1) == b.charAt(c - 1) ? 0 : 1));
                if (r > 1 && c > 1 && a.charAt(r - 1) == b.charAt(c - 2) && a.charAt(r - 2) == b.charAt(c - 1)) v = Math.min(v, d[r - 2][c - 2] + 1);
                d[r][c] = v; rowMin = Math.min(rowMin, v);
            }
            if (rowMin > limit) return rowMin;
        }
        return d[rows - 1][cols - 1];
    }

    private static String fold(String raw) { return raw == null ? "" : Normalizer.normalize(raw, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT); }
    private static void flushWord(StringBuilder w, List<String> ws) { if (w.length() > 0) { ws.add(w.toString()); w.setLength(0); } }
    private static boolean isLatin(String t) { for (int i = 0; i < t.length(); i++) if (isIdeographic(t.charAt(i))) return false; return true; }
    private static boolean isIdeographic(char c) {
        try {
            var s = Character.UnicodeScript.of(c);
            return s == Character.UnicodeScript.HAN || s == Character.UnicodeScript.HIRAGANA || s == Character.UnicodeScript.KATAKANA
                    || s == Character.UnicodeScript.HANGUL || s == Character.UnicodeScript.BOPOMOFO;
        } catch (IllegalArgumentException ignored) { return false; }
    }
}
