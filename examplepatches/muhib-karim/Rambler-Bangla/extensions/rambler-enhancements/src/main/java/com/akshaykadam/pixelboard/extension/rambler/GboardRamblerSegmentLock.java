package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.packedSet;

import java.util.*;
import java.util.regex.Pattern;

public final class GboardRamblerSegmentLock {
    static final int PIN_AUTO = 0, PIN_BN = 1, PIN_EN = 2;
    private static final long PIN_TTL_MS = 120000L;

    static final Pattern HANDLE_SPAN = Pattern.compile("(?<![A-Za-z0-9_.])@[A-Za-z0-9_]+");
    static final Pattern TIME_SUFFIX = Pattern.compile("(?i)(?<=\\d)(?::\\d{2})?\\s*[ap]m\\b");

    static final HashSet<String> GARBLE_ALLOWLIST = packedSet("hwen|ting|autputted|drambler|swoitcher|anglisa");
    static final HashSet<String> PROTECT_BN = packedSet(
            "abong|albot|ananda|anmone|aslen|asman|asmani|astam|avast|bazar|bhabchilam|bhabte|bhalo|bhang|bhenge|bikel|birat|bolbo|bolchi|bolle|bolte|botol|bujhlam|bujho|"
            + "bujhtese|cakri|caple|caplo|capte|capti|chabi|chaibo|chailam|chaile|chand|chara|chilo|chole|choto|cinte|colbe|colbi|colbo|colle|collen|colli|collo|cupse|daray|"
            + "dekhbo|dekhi|dekho|dorkar|dupur|fellen|fitna|fusle|gamla|giyechilam|gobre|gotokal|hamla|haque|hoilo|hoise|hoitase|jabod|jachchi|jachhe|jante|kajer|kalrate|"
            + "kamra|kamrate|khabar|khabo|kharap|khushi|kichu|kinte|kinten|konta|korba|korbo|korchi|lagbe|lagche|likhte|mamla|mamlay|mante|manto|markin|naxal|nicchi|pagla|"
            + "palta|palte|palti|parba|parbo|porbo|pubali|rohman|ronger|sakkale|samla|samna|samne|sanjana|shunbo|sokal|somak|sonar|sondha|suman|tahole|taratari|thakbe|thakbo|"
            + "thaki|thame|thamo|tinta|toiri|tomar|tomrato|tumpa|utser");
    static final HashSet<String> BANGLA_FUNC = packedSet("ami|ta|ki|er|to|na|se|je");

    private static final String[][] EN_INFLECT_SUFFIXES = {{"ing","e"}, {"ing",""}, {"ed","e"}, {"ed",""}, {"es",""}, {"s",""}, {"ly",""}, {"er",""}, {"est",""}};
    private static final String[] EN_Y_TO_I_SUFFIXES = {"ier", "iest", "ied", "ies", "ily", "iness"}, EN_DOUBLE_SUFFIXES = {"ing", "ed"};

    private static volatile String[][] sEdIndex;
    private static int sPin = PIN_AUTO;
    private static long sPinAt = 0L;

    private GboardRamblerSegmentLock() {}

    public static synchronized void setPin(int pin) {
        sPin = (pin != PIN_BN && pin != PIN_EN) ? PIN_AUTO : pin;
        sPinAt = sPin == PIN_AUTO ? 0L : System.currentTimeMillis();
    }

    public static synchronized void resetPin() { sPin = PIN_AUTO; sPinAt = 0L; }

    private static int lane() {
        int pin; long at;
        synchronized (GboardRamblerSegmentLock.class) { pin = sPin; at = sPinAt; }
        if (pin == PIN_AUTO) return PIN_AUTO;
        if (at != 0L && System.currentTimeMillis() - at <= PIN_TTL_MS) return pin;
        resetPin(); return PIN_AUTO;
    }

    private static boolean isAsciiAlpha(String str) {
        for (int i = 0, n = str.length(); i < n; i++) { char c = str.charAt(i); if (c < 'a' || c > 'z') return false; }
        return true;
    }

    @SuppressWarnings("unchecked")
    private static String[][] edIndex() {
        String[][] idx = sEdIndex; if (idx != null) return idx;
        synchronized (GboardRamblerSegmentLock.class) {
            if ((idx = sEdIndex) != null) return idx;
            Set<String> english = GboardRamblerScriptFix.ENGLISH;
            if (english == null) { GboardRamblerScriptFix.ensureDictionary(); english = GboardRamblerScriptFix.ENGLISH; }
            if (english == null || english.isEmpty()) return null;
            ArrayList<String>[] buckets = new ArrayList[26 * 9];
            for (String w : english) {
                int len = w == null ? 0 : w.length();
                if (len >= 4 && len <= 12 && isAsciiAlpha(w)) {
                    int b = (w.charAt(0) - 'a') * 9 + (len - 4);
                    if (buckets[b] == null) buckets[b] = new ArrayList<>(16);
                    buckets[b].add(w);
                }
            }
            String[][] built = new String[26 * 9][];
            for (int b = 0; b < buckets.length; b++) if (buckets[b] != null) built[b] = buckets[b].toArray(new String[0]);
            return (sEdIndex = built);
        }
    }

    private static boolean editDist1(String a, String b) {
        int la = a.length(), lb = b.length();
        if (la == lb) {
            int diffs = 0; for (int i = 0; i < la; i++) if (a.charAt(i) != b.charAt(i) && ++diffs > 1) return false;
            return diffs == 1;
        }
        if (Math.abs(la - lb) != 1) return false;
        String shorter = la < lb ? a : b, longer = la < lb ? b : a;
        int i = 0, j = 0; boolean skipped = false;
        while (i < shorter.length() && j < longer.length()) {
            if (shorter.charAt(i) == longer.charAt(j)) { i++; j++; } else if (skipped) return false; else { j++; skipped = true; }
        }
        return true;
    }

    static boolean nearEnglishED1(String str) {
        int n = str.length(); if (n < 5 || n > 13 || !isAsciiAlpha(str)) return false;
        String[][] idx = edIndex(); if (idx == null) return false;
        int base = (str.charAt(0) - 'a') * 9; char cLast = str.charAt(n - 1);
        for (int len = n - 1, maxLen = Math.min(12, n + 1); len <= maxLen; len++) {
            String[] bucket = idx[base + (len - 4)]; if (bucket == null) continue;
            for (String w : bucket) if (w.charAt(w.length() - 1) == cLast && editDist1(str, w)) return true;
        }
        return false;
    }

    static String convertLoan(String raw, String lo) {
        String out = GboardRamblerScriptFix.convertTokenLoan(lo, lo);
        if (out == null && lo.indexOf('c') >= 0) { String r = lo.replace('c', 'k'); out = GboardRamblerScriptFix.convertTokenLoan(r, r); }
        if (out != null || (lo.indexOf('c') < 0 && lo.indexOf('x') < 0)) return out;
        String r2 = lo.replace('c', 'k').replace("x", "ks"); return GboardRamblerScriptFix.convertTokenLoan(r2, r2);
    }

    static String singleVowel(String str) { return singleVowel(str, false); }
    private static String singleVowel(String str, boolean afterHyphen) {
        return switch (str) { case "a" -> "আ"; case "e" -> "এ"; case "i" -> afterHyphen ? "ই" : "আই"; case "o" -> "ও"; default -> null; };
    }

    static boolean englishByInflection(String word) {
        if (word == null || word.length() < 5) return false;
        Set<String> en = GboardRamblerScriptFix.ENGLISH; if (en == null || en.isEmpty()) return false;
        int wLen = word.length();
        for (String[] pair : EN_INFLECT_SUFFIXES) {
            int sLen = pair[0].length(); if (wLen - sLen >= 3 && word.endsWith(pair[0]) && en.contains(word.substring(0, wLen - sLen) + pair[1])) return true;
        }
        for (String suf : EN_Y_TO_I_SUFFIXES) {
            int sLen = suf.length(); if (wLen - sLen >= 4 && word.endsWith(suf) && en.contains(word.substring(0, wLen - sLen) + "y")) return true;
        }
        for (String suf : EN_DOUBLE_SUFFIXES) {
            int sl = wLen - suf.length();
            if (sl >= 4 && word.endsWith(suf) && word.charAt(sl - 1) == word.charAt(sl - 2)
                    && "bcdfgklmnprstz".indexOf(word.charAt(sl - 1)) >= 0 && en.contains(word.substring(0, sl - 1))) return true;
        }
        return false;
    }

    public static String process(String text) {
        if (text == null || text.isEmpty() || GboardRamblerScriptFix.ensureDictionary() == 0) return text;
        int lane = lane();
        if (lane == PIN_EN) { GboardRamblerDiag.bump("v29-lane-en"); return text; }
        if (lane == PIN_BN) GboardRamblerDiag.bump("v29-lane-bn");
        else { String sent = GboardRamblerSentenceLang.process(text); if (sent != null) return sent; }
        boolean[] prot = GboardRamblerScriptFix.markProtectedSpans(text, HANDLE_SPAN, TIME_SUFFIX, GboardRamblerSentenceLang.HASHTAG, GboardRamblerScriptFix.ALPHANUM_CODE_SPAN);
        int n = text.length(), converted = 0, lastCopied = 0; StringBuilder out = null;
        for (int i = 0; i < n; ) {
            if (!GboardRamblerScriptFix.isLatinLetter(text.charAt(i))) { i++; continue; }
            int j = i + 1; while (j < n && GboardRamblerScriptFix.isLatinLetter(text.charAt(j))) j++;
            while (j + 1 < n && (text.charAt(j) == '\'' || text.charAt(j) == '\u2019') && GboardRamblerScriptFix.isLatinLetter(text.charAt(j + 1))) {
                j++; while (j < n && GboardRamblerScriptFix.isLatinLetter(text.charAt(j))) j++;
            }
            if (prot == null || !prot[i]) {
                String tok = text.substring(i, j), lo = GboardRamblerPayloadCodec.fastLowerAscii(tok, false);
                String mapped = tok.length() == 1 ? singleVowel(lo, i > 0 && text.charAt(i - 1) == '-') : GboardRamblerTier1.get(lo);
                if (mapped != null && tok.length() > 1) GboardRamblerDiag.bump("v29-t1");
                else if (mapped == null && tok.length() > 1) mapped = convertLoan(tok, lo);
                if (mapped != null) { if (out == null) out = new StringBuilder(n + 16); out.append(text, lastCopied, i).append(mapped); lastCopied = j; converted++; }
            }
            i = j;
        }
        if (converted > 0) GboardRamblerScriptFixSettings.incrementConverted();
        return GboardRamblerBanglaNormalizer.normalize(out == null ? text : out.append(text, lastCopied, n).toString(), false);
    }
}
