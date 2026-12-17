package com.akshaykadam.pixelboard.extension.rambler;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Computes both un-normalized raw exact WER/CER (raw prediction vs canonical reference) and
 * normalized WER/CER (NFC + hyphen-case-suffix join + punctuation-stripped + ASCII casefolded)
 * so normalizer regressions cannot be masked by double-normalizing both sides.
 */
final class BenchmarkErrorMetrics {

    private static final String[] ORDERED_JOINABLE_SUFFIXES = {
            "\u0997\u09c1\u09b2\u09cb", // গুলো
            "\u0997\u09c1\u09b2\u09be", // গুলা
            "\u09b0\u09be",             // রা
            "\u0995\u09c7",             // কে
            "\u099f\u09be",             // টা
            "\u099f\u09bf",             // টি
            "\u09a4\u09c7",             // তে
            "\u098f\u09b0",             // এর
            "\u0987",                   // ই
            "\u0993"                    // ও
    };

    private int scoredCases;
    private long rawWordErrors;
    private long rawRefWords;
    private long rawCharErrors;
    private long rawRefChars;
    private long normWordErrors;
    private long normRefWords;
    private long normCharErrors;
    private long normRefChars;

    void record(String canonicalRef, String rawActual) {
        String ref = canonicalRef == null ? "" : canonicalRef;
        String hyp = rawActual == null ? "" : rawActual;
        scoredCases++;

        List<String> rawRefTok = tokenizeRaw(ref);
        List<String> rawHypTok = tokenizeRaw(hyp);
        rawWordErrors += editDistanceStrings(rawRefTok, rawHypTok);
        rawRefWords += rawRefTok.size();
        rawCharErrors += editDistanceChars(ref, hyp);
        rawRefChars += ref.length();

        List<String> normRefTok = tokenizeNormalized(ref);
        List<String> normHypTok = tokenizeNormalized(hyp);
        normWordErrors += editDistanceStrings(normRefTok, normHypTok);
        normRefWords += normRefTok.size();
        String normRefStr = joinSpaces(normRefTok);
        String normHypStr = joinSpaces(normHypTok);
        normCharErrors += editDistanceChars(normRefStr, normHypStr);
        normRefChars += normRefStr.length();
    }

    int getScoredCases() {
        return scoredCases;
    }

    double getRawWer() {
        return ratio(rawWordErrors, rawRefWords);
    }

    double getRawCer() {
        return ratio(rawCharErrors, rawRefChars);
    }

    double getNormWer() {
        return ratio(normWordErrors, normRefWords);
    }

    double getNormCer() {
        return ratio(normCharErrors, normRefChars);
    }

    String toJsonBlock(String indent) {
        String inner = indent + "  ";
        StringBuilder sb = new StringBuilder(384);
        sb.append(indent).append("\"error_metrics\": {\n");
        sb.append(inner).append("\"scored_cases\": ").append(scoredCases).append(",\n");
        sb.append(inner).append("\"raw_word_errors\": ").append(rawWordErrors).append(",\n");
        sb.append(inner).append("\"raw_ref_words\": ").append(rawRefWords).append(",\n");
        sb.append(inner).append(String.format(Locale.US, "\"raw_wer\": %.6f,\n", getRawWer()));
        sb.append(inner).append("\"raw_char_errors\": ").append(rawCharErrors).append(",\n");
        sb.append(inner).append("\"raw_ref_chars\": ").append(rawRefChars).append(",\n");
        sb.append(inner).append(String.format(Locale.US, "\"raw_cer\": %.6f,\n", getRawCer()));
        sb.append(inner).append("\"norm_word_errors\": ").append(normWordErrors).append(",\n");
        sb.append(inner).append("\"norm_ref_words\": ").append(normRefWords).append(",\n");
        sb.append(inner).append(String.format(Locale.US, "\"norm_wer\": %.6f,\n", getNormWer()));
        sb.append(inner).append("\"norm_char_errors\": ").append(normCharErrors).append(",\n");
        sb.append(inner).append("\"norm_ref_chars\": ").append(normRefChars).append(",\n");
        sb.append(inner).append(String.format(Locale.US, "\"norm_cer\": %.6f\n", getNormCer()));
        sb.append(indent).append("}");
        return sb.toString();
    }

    private static double ratio(long num, long den) {
        if (den == 0L) {
            return num == 0L ? 0.0 : 1.0;
        }
        return (double) num / (double) den;
    }

    static List<String> tokenizeRaw(String s) {
        List<String> out = new ArrayList<>();
        if (s == null || s.isEmpty()) return out;
        int n = s.length(), i = 0;
        while (i < n) {
            while (i < n && Character.isWhitespace(s.charAt(i))) i++;
            if (i >= n) break;
            int j = i + 1;
            while (j < n && !Character.isWhitespace(s.charAt(j))) j++;
            out.add(s.substring(i, j));
            i = j;
        }
        return out;
    }

    static String normalizeContractText(String s) {
        if (s == null || s.isEmpty()) return "";
        String nfc = Normalizer.normalize(s, Normalizer.Form.NFC);
        int n = nfc.length();
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char c = nfc.charAt(i);
            if (GboardRamblerPayloadCodec.isHyphen(c)
                    && i > 0 && GboardRamblerPayloadCodec.isBengaliWordChar(nfc.charAt(i - 1))) {
                String matchedSuffix = matchJoinableSuffix(nfc, i + 1);
                if (matchedSuffix != null) {
                    int after = i + 1 + matchedSuffix.length();
                    if (after == n || !GboardRamblerPayloadCodec.isBengaliWordChar(nfc.charAt(after))) {
                        continue;
                    }
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static String matchJoinableSuffix(String s, int pos) {
        for (String suf : ORDERED_JOINABLE_SUFFIXES) {
            if (s.startsWith(suf, pos) && GboardRamblerBanglaNormalizer.JOINABLE_CASE_SUFFIXES.contains(suf)) {
                return suf;
            }
        }
        return null;
    }

    static List<String> tokenizeNormalized(String s) {
        String norm = normalizeContractText(s);
        List<String> out = new ArrayList<>();
        int n = norm.length(), i = 0;
        while (i < n) {
            char c = norm.charAt(i);
            if (GboardRamblerPayloadCodec.isBengaliWordChar(c)) {
                int j = i + 1;
                while (j < n && GboardRamblerPayloadCodec.isBengaliWordChar(norm.charAt(j))) j++;
                out.add(norm.substring(i, j));
                i = j;
            } else if (GboardRamblerPayloadCodec.isBengaliDigit(c)) {
                int j = i + 1;
                while (j < n && GboardRamblerPayloadCodec.isBengaliDigit(norm.charAt(j))) j++;
                out.add(norm.substring(i, j));
                i = j;
            } else if (isWordInnerChar(c)) {
                int j = i + 1;
                while (j < n) {
                    char cj = norm.charAt(j);
                    if (isWordInnerChar(cj)) {
                        j++;
                    } else if ((cj == '\'' || cj == '\u2019') && j + 1 < n && isWordInnerChar(norm.charAt(j + 1))) {
                        j++;
                    } else {
                        break;
                    }
                }
                out.add(tokenKey(norm.substring(i, j)));
                i = j;
            } else {
                i++;
            }
        }
        return out;
    }

    private static boolean isWordInnerChar(char c) {
        return Character.isLetterOrDigit(c)
                && !GboardRamblerPayloadCodec.isBengaliWordChar(c)
                && !GboardRamblerPayloadCodec.isBengaliDigit(c);
    }

    private static String tokenKey(String token) {
        for (int i = 0, n = token.length(); i < n; i++) {
            if (token.charAt(i) >= 128) return token;
        }
        return token.toLowerCase(Locale.ROOT);
    }

    private static String joinSpaces(List<String> tokens) {
        if (tokens.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(tokens.size() * 6);
        for (int i = 0; i < tokens.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(tokens.get(i));
        }
        return sb.toString();
    }

    static int editDistanceStrings(List<String> a, List<String> b) {
        int n = a.size(), m = b.size();
        if (n == 0) return m;
        if (m == 0) return n;
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            String ai = a.get(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = ai.equals(b.get(j - 1)) ? 0 : 1;
                curr[j] = Math.min(Math.min(prev[j] + 1, curr[j - 1] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[m];
    }

    static int editDistanceChars(String a, String b) {
        int n = a.length(), m = b.length();
        if (n == 0) return m;
        if (m == 0) return n;
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            char ai = a.charAt(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = ai == b.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(Math.min(prev[j] + 1, curr[j - 1] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[m];
    }
}
