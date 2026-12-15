package com.akshaykadam.pixelboard.extension.rambler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GboardRamblerSegmentLock {
    static final int PIN_AUTO = 0;
    static final int PIN_BN = 1;
    static final int PIN_EN = 2;
    private static final long PIN_TTL_MS = 120000L;

    static final Pattern HANDLE_SPAN = Pattern.compile("(?<![A-Za-z0-9_.])@[A-Za-z0-9_]+");
    static final Pattern TIME_SUFFIX = Pattern.compile("(?i)(?<=\\d)(?::\\d{2})?\\s*[ap]m\\b");

    static final HashSet<String> GARBLE_ALLOWLIST = GboardRamblerPayloadCodec.stringSet(
            "hwen", "ting", "autputted", "drambler", "swoitcher", "anglisa");
    static final HashSet<String> PROTECT_BN = GboardRamblerPayloadCodec.stringSet(
            "abong", "albot", "ananda", "anmone", "aslen", "asman", "asmani", "astam", "avast", "bazar",
            "bhabchilam", "bhabte", "bhalo", "bhang", "bhenge", "bikel", "birat", "bolbo", "bolchi", "bolle",
            "bolte", "botol", "bujhlam", "bujho", "bujhtese", "cakri", "caple", "caplo", "capte", "capti",
            "chabi", "chaibo", "chailam", "chaile", "chand", "chara", "chilo", "chole", "choto", "cinte",
            "colbe", "colbi", "colbo", "colle", "collen", "colli", "collo", "cupse", "daray", "dekhbo",
            "dekhi", "dekho", "dorkar", "dupur", "fellen", "fitna", "fusle", "gamla", "giyechilam", "gobre",
            "gotokal", "hamla", "haque", "hoilo", "hoise", "hoitase", "jabod", "jachchi", "jachhe", "jante",
            "kajer", "kalrate", "kamra", "kamrate", "khabar", "khabo", "kharap", "khushi", "kichu", "kinte",
            "kinten", "konta", "korba", "korbo", "korchi", "lagbe", "lagche", "likhte", "mamla", "mamlay",
            "mante", "manto", "markin", "naxal", "nicchi", "pagla", "palta", "palte", "palti", "parba",
            "parbo", "porbo", "pubali", "rohman", "ronger", "sakkale", "samla", "samna", "samne", "sanjana",
            "shunbo", "sokal", "somak", "sonar", "sondha", "suman", "tahole", "taratari", "thakbe", "thakbo",
            "thaki", "thame", "thamo", "tinta", "toiri", "tomar", "tomrato", "tumpa", "utser");
    static final HashSet<String> BANGLA_FUNC = GboardRamblerPayloadCodec.stringSet(
            "ami", "ta", "ki", "er", "to", "na", "se", "je");

    private static final String[][] EN_INFLECT_SUFFIXES = {
            {"ing", "e"}, {"ing", ""}, {"ed", "e"}, {"ed", ""},
            {"es", ""}, {"s", ""}, {"ly", ""}, {"er", ""}, {"est", ""}
    };
    private static final String[] EN_Y_TO_I_SUFFIXES = {"ier", "iest", "ied", "ies", "ily", "iness"};
    private static final String[] EN_DOUBLE_SUFFIXES = {"ing", "ed"};

    private static volatile HashMap<String, ArrayList<String>> sEdIndex;
    private static int sPin = 0;
    private static long sPinAt = 0L;

    private GboardRamblerSegmentLock() {}

    public static synchronized void setPin(int pin) {
        if (pin != PIN_BN && pin != PIN_EN) pin = PIN_AUTO;
        sPin = pin;
        sPinAt = pin == PIN_AUTO ? 0L : System.currentTimeMillis();
    }

    public static synchronized void resetPin() {
        sPin = PIN_AUTO;
        sPinAt = 0L;
    }

    private static int lane() {
        int pin;
        long at;
        synchronized (GboardRamblerSegmentLock.class) { pin = sPin; at = sPinAt; }
        if (pin == PIN_AUTO) return PIN_AUTO;
        if (at != 0L && System.currentTimeMillis() - at <= PIN_TTL_MS) return pin;
        resetPin();
        return PIN_AUTO;
    }

    private static boolean isAsciiAlpha(String str) {
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c < 'a' || c > 'z') return false;
        }
        return true;
    }

    private static HashMap<String, ArrayList<String>> edIndex() {
        HashMap<String, ArrayList<String>> map = sEdIndex;
        if (map != null) return map;
        synchronized (GboardRamblerSegmentLock.class) {
            if ((map = sEdIndex) != null) return map;
            Set<String> english = GboardRamblerScriptFix.ENGLISH;
            if (english == null) { GboardRamblerScriptFix.ensureDictionary(); english = GboardRamblerScriptFix.ENGLISH; }
            if (english == null || english.isEmpty()) return new HashMap<>(0);
            HashMap<String, ArrayList<String>> built = new HashMap<>(1024);
            for (String w : english) {
                if (w != null && w.length() >= 4 && w.length() <= 12 && isAsciiAlpha(w)) {
                    built.computeIfAbsent(w.charAt(0) + ":" + w.length(), k -> new ArrayList<>(16)).add(w);
                }
            }
            sEdIndex = built;
            return built;
        }
    }

    private static boolean editDist1(String a, String b) {
        int la = a.length(), lb = b.length();
        if (la == lb) {
            int diffs = 0;
            for (int i = 0; i < la; i++) if (a.charAt(i) != b.charAt(i) && ++diffs > 1) return false;
            return diffs == 1;
        }
        if (Math.abs(la - lb) != 1) return false;
        String shorter = la < lb ? a : b, longer = la < lb ? b : a;
        int i = 0, j = 0;
        boolean skipped = false;
        while (i < shorter.length() && j < longer.length()) {
            if (shorter.charAt(i) == longer.charAt(j)) { i++; j++; }
            else { if (skipped) return false; j++; skipped = true; }
        }
        return true;
    }

    static boolean nearEnglishED1(String str) {
        if (str.length() < 5 || str.length() > 13 || !isAsciiAlpha(str)) return false;
        HashMap<String, ArrayList<String>> idx = edIndex();
        char c0 = str.charAt(0), cLast = str.charAt(str.length() - 1);
        for (int len = str.length() - 1; len <= str.length() + 1; len++) {
            ArrayList<String> bucket = idx.get(c0 + ":" + len);
            if (bucket == null) continue;
            for (int i = 0; i < bucket.size(); i++) {
                String w = bucket.get(i);
                if (w.charAt(w.length() - 1) == cLast && editDist1(str, w)) return true;
            }
        }
        return false;
    }

    static String convertLoan(String raw, String lo) {
        String out = GboardRamblerScriptFix.convertTokenLoan(lo, lo);
        if (out == null) { String r = lo.replace("c", "k"); out = GboardRamblerScriptFix.convertTokenLoan(r, r); }
        if (out != null) return out;
        String r2 = lo.replace("c", "k").replace("x", "ks");
        return GboardRamblerScriptFix.convertTokenLoan(r2, r2);
    }

    static String singleVowel(String str) { return singleVowel(str, false); }

    private static String singleVowel(String str, boolean afterHyphen) {
        return switch (str) {
            case "a" -> "আ";
            case "e" -> "এ";
            case "i" -> afterHyphen ? "ই" : "আই";
            case "o" -> "ও";
            default -> null;
        };
    }

    static boolean englishByInflection(String word) {
        if (word == null || word.length() < 5) return false;
        Set<String> english = GboardRamblerScriptFix.ENGLISH;
        if (english == null || english.isEmpty()) return false;
        for (String[] pair : EN_INFLECT_SUFFIXES) {
            if (word.endsWith(pair[0]) && word.length() - pair[0].length() >= 3
                    && english.contains(word.substring(0, word.length() - pair[0].length()) + pair[1])) return true;
        }
        for (String suf : EN_Y_TO_I_SUFFIXES) {
            if (word.endsWith(suf) && word.length() - suf.length() >= 4
                    && english.contains(word.substring(0, word.length() - suf.length()) + "y")) return true;
        }
        for (String suf : EN_DOUBLE_SUFFIXES) {
            if (word.endsWith(suf) && word.length() - suf.length() >= 4) {
                String stem = word.substring(0, word.length() - suf.length());
                int len = stem.length();
                char last = stem.charAt(len - 1);
                if (last == stem.charAt(len - 2) && "bcdfgklmnprstz".indexOf(last) >= 0
                        && english.contains(stem.substring(0, len - 1))) return true;
            }
        }
        return false;
    }

    public static String process(String text) {
        if (text == null || text.isEmpty() || GboardRamblerScriptFix.ensureDictionary() == 0) return text;
        int lane = lane();
        if (lane == PIN_EN) { GboardRamblerDiag.bump("v29-lane-en"); return text; }
        if (lane == PIN_BN) {
            GboardRamblerDiag.bump("v29-lane-bn");
        } else {
            String sent = GboardRamblerSentenceLang.process(text);
            if (sent != null) return sent;
        }

        int n = text.length();
        boolean[] prot = new boolean[n];
        markSpan(prot, GboardRamblerScriptFix.URL_SPAN.matcher(text), n);
        markSpan(prot, HANDLE_SPAN.matcher(text), n);
        markSpan(prot, TIME_SUFFIX.matcher(text), n);
        markSpan(prot, GboardRamblerSentenceLang.HASHTAG.matcher(text), n);
        markSpan(prot, GboardRamblerScriptFix.ALPHANUM_CODE_SPAN.matcher(text), n);

        StringBuilder out = new StringBuilder(n + 16);
        int converted = 0;
        for (int i = 0; i < n; ) {
            char c = text.charAt(i);
            if (!GboardRamblerScriptFix.isLatinLetter(c)) { out.append(c); i++; continue; }
            int j = i + 1;
            while (j < n && GboardRamblerScriptFix.isLatinLetter(text.charAt(j))) j++;
            while (j + 1 < n && (text.charAt(j) == '\'' || text.charAt(j) == '\u2019')
                    && GboardRamblerScriptFix.isLatinLetter(text.charAt(j + 1))) {
                j++;
                while (j < n && GboardRamblerScriptFix.isLatinLetter(text.charAt(j))) j++;
            }
            String tok = text.substring(i, j);
            if (prot[i]) {
                out.append(tok);
            } else {
                String lo = tok.toLowerCase(Locale.US);
                String mapped;
                if (tok.length() == 1) {
                    mapped = singleVowel(lo, i > 0 && text.charAt(i - 1) == '-');
                } else if ((mapped = GboardRamblerTier1.get(lo)) != null) {
                    GboardRamblerDiag.bump("v29-t1");
                } else {
                    mapped = convertLoan(tok, lo);
                }
                if (mapped != null) { out.append(mapped); converted++; }
                else out.append(tok);
            }
            i = j;
        }
        if (converted > 0) GboardRamblerScriptFixSettings.incrementConverted();
        return GboardRamblerBanglaNormalizer.normalize(out.toString(), false);
    }

    private static void markSpan(boolean[] prot, Matcher m, int n) {
        while (m.find()) for (int k = m.start(); k < m.end() && k < n; k++) prot[k] = true;
    }
}
