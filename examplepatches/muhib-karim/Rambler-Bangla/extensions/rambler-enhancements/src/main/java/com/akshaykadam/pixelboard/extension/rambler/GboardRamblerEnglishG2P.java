package com.akshaykadam.pixelboard.extension.rambler;

import java.util.ArrayList;
import java.util.Set;

/**
 * Rule-based English Grapheme-to-Phoneme (G2P) to Bangladeshi Bengali phonological converter.
 * Handles arbitrary unseen English words as well as {@code <English stem> + <Bengali suffix>}
 * hybrids (e.g., {@code outpute -> আউটপুটে}, {@code keyboarde -> কিবোর্ডে},
 * {@code projecter -> প্রজেক্টের}, {@code ramblarer -> রাম্বলারের}) without manual per-word patches.
 */
public final class GboardRamblerEnglishG2P {
    private static final String[][] BN_ENCLITIC_SUFFIXES = new String[][] {
            {"gulote", "গুলোতে"},
            {"guloke", "গুলোকে"},
            {"gulor", "গুলোর"},
            {"gulo", "গুলো"},
            {"gula", "গুলা"},
            {"take", "টাকে"},
            {"tate", "টাতে"},
            {"tar", "টার"},
            {"tai", "টাই"},
            {"tao", "টাও"},
            {"ta", "টা"},
            {"ti", "টি"},
            {"ke", "কে"},
            {"te", "তে"},
            {"er", "ের"},
            {"ra", "রা"},
            {"r", "র"},
            {"e", "ে"}
    };

    private static final class Ph {
        final String code;
        final boolean isVowel;

        Ph(String code, boolean isVowel) {
            this.code = code;
            this.isVowel = isVowel;
        }
    }

    private static final String[][] EN_DERIV_PREFIXES = new String[][] {
            {"under", "\u0986\u09a8\u09cd\u09a1\u09be\u09b0"},
            {"multi", "\u09ae\u09be\u09b2\u09cd\u099f\u09bf"},
            {"super", "\u09b8\u09c1\u09aa\u09be\u09b0"},
            {"inter", "\u0987\u09a8\u09cd\u099f\u09be\u09b0"},
            {"micro", "\u09ae\u09be\u0987\u0995\u09cd\u09b0\u09cb"},
            {"macro", "\u09ae\u09cd\u09af\u09be\u0995\u09cd\u09b0\u09cb"},
            {"ultra", "\u0986\u09b2\u09cd\u099f\u09cd\u09b0\u09be"},
            {"cyber", "\u09b8\u09be\u0987\u09ac\u09be\u09b0"},
            {"pseudo", "\u09b8\u09bf\u0989\u09a1\u09cb"},
            {"anti", "\u0985\u09cd\u09af\u09be\u09a8\u09cd\u099f\u09bf"},
            {"auto", "\u0985\u099f\u09cb"},
            {"over", "\u0993\u09ad\u09be\u09b0"},
            {"post", "\u09aa\u09cb\u09b8\u09cd\u099f"},
            {"meta", "\u09ae\u09c7\u099f\u09be"},
            {"semi", "\u09b8\u09c7\u09ae\u09bf"},
            {"tele", "\u099f\u09c7\u09b2\u09bf"},
            {"mini", "\u09ae\u09bf\u09a8\u09bf"},
            {"mega", "\u09ae\u09c7\u0997\u09be"},
            {"dis", "\u09a1\u09bf\u09b8"},
            {"mis", "\u09ae\u09bf\u09b8"},
            {"pre", "\u09aa\u09cd\u09b0\u09bf"},
            {"non", "\u09a8\u09a8"},
            {"sub", "\u09b8\u09be\u09ac"},
            {"un", "\u0986\u09a8"},
            {"re", "\u09b0\u09bf"}
    };

    private static final String[] EN_DERIV_SUFFIXES = new String[] {
            "able", "ible", "ment", "ness", "less", "wise", "ware", "hood", "ship",
            "ally", "ful", "ous", "ive", "ity", "ist", "ize", "ise", "ly"
    };

    private static final String[] COMP_INFL_SUFFIXES = new String[] {
            "ings", "ing", "ed", "es", "s", "er", "ly"
    };

    private static final Set<String> BOUND_SUFFIX_NOT_WORD = buildBoundSuffixSet();

    private static Set<String> buildBoundSuffixSet() {
        java.util.HashSet<String> s = new java.util.HashSet<>(24);
        java.util.Collections.addAll(s,
                "ing", "ers", "est", "ish", "ism", "ist", "ize", "ise",
                "ous", "ive", "ary", "ory", "ity", "ion", "ment", "ness", "less",
                "able", "ible", "tion", "sion");
        return java.util.Collections.unmodifiableSet(s);
    }

    private GboardRamblerEnglishG2P() {
    }

    /** Returns true if {@code lo} is in {@code englishSet}, a compound/derived English word, or an English stem + Bengali suffix. */
    public static boolean isEnglishOrInflected(String lo, Set<String> englishSet) {
        if (!isAsciiLower(lo)) {
            return false;
        }
        if (englishSet != null && englishSet.contains(lo)) {
            return true;
        }
        return findInflectedStem(lo, englishSet) != null || isEnglishCompoundOrDerived(lo, englishSet);
    }

    /**
     * Returns true if an unseen ASCII-lowercase word is a compound of two known English words
     * (e.g. {@code foolproof}, {@code darkmode}) or an English derivational form (e.g. {@code foolproofing},
     * {@code autolearn}), while rejecting attested Banglish/Bengali lexicon words.
     */
    public static boolean isEnglishCompoundOrDerived(String lo, Set<String> englishSet) {
        if (!isAsciiLower(lo) || englishSet == null || lo.length() < 6) {
            return false;
        }
        if (isAttestedBanglish(lo)) {
            return false;
        }
        return findEnglishCompoundSplit(lo, englishSet) != null
                || findCompoundedInflection(lo, englishSet) != null
                || findDerivationalPrefixSplit(lo, englishSet) != null
                || findDerivationalSuffixSplit(lo, englishSet) != null;
    }

    /**
     * Returns true if an unseen lowercase token carries unmistakable English-only Latinate
     * morphology (e.g. {@code toption}, {@code shoption}, {@code monetization}) that never occurs
     * in Romanized Bengali, so it routes through English G2P instead of letter-by-letter Banglish.
     */
    public static boolean looksLikeEnglishMorphology(String lo) {
        if (!isAsciiLower(lo) || lo.length() < 6 || isAttestedBanglish(lo)
                || GboardRamblerSentenceLang.BN_DIGRAPH.matcher(lo).find()) {
            return false;
        }
        return lo.endsWith("tion")
                || lo.endsWith("tions")
                || lo.endsWith("sion")
                || lo.endsWith("sions")
                || lo.endsWith("cious")
                || lo.endsWith("tious")
                || lo.endsWith("ment")
                || lo.endsWith("ments")
                || lo.endsWith("ness")
                || (lo.length() >= 7 && (lo.endsWith("able") || lo.endsWith("ible")))
                || lo.endsWith("izing")
                || lo.endsWith("ising")
                || lo.endsWith("ized")
                || lo.endsWith("ised");
    }

    /**
     * Converts an unseen English word (or compound/derived word, or English stem + Bengali case suffix)
     * to natural Bangladeshi Bengali loanword orthography.
     */
    public static String transliterate(String lo, Set<String> englishSet) {
        if (!isAsciiLower(lo)) {
            return null;
        }
        if (englishSet == null || !englishSet.contains(lo)) {
            String[] split = findInflectedStem(lo, englishSet);
            if (split != null) {
                String stem = split[0];
                String sufRom = split[1];
                String sufBn = split[2];
                String stemBn = resolveEnglishStem(stem, englishSet);
                if (stemBn != null && !stemBn.isEmpty()) {
                    String joined = GboardRamblerPhoneticDecoder.joinSuffix(stemBn, sufRom, sufBn);
                    if (joined != null) {
                        return joined;
                    }
                    if ("e".equals(sufRom) && !isBnConsonantChar(stemBn.charAt(stemBn.length() - 1))) {
                        return stemBn + "\u09af\u09bc\u09c7"; // য়ে (NFC) after vowel-ending stems
                    }
                }
            }
            if (englishSet != null && !isAttestedBanglish(lo)) {
                String[] comp = findEnglishCompoundSplit(lo, englishSet);
                if (comp != null) {
                    String combined = resolveAndConcat(
                            resolveEnglishStem(comp[0], englishSet),
                            resolveEnglishStem(comp[1], englishSet));
                    if (combined != null) {
                        return combined;
                    }
                }
                String[] compInfl = findCompoundedInflection(lo, englishSet);
                if (compInfl != null) {
                    String[] baseComp = findEnglishCompoundSplit(compInfl[0], englishSet);
                    if (baseComp != null) {
                        String leftBn = resolveEnglishStem(baseComp[0], englishSet);
                        String rightForm = baseComp[1] + compInfl[1];
                        String rightBn = resolveEnglishStem(rightForm, englishSet);
                        String combined = resolveAndConcat(leftBn, rightBn);
                        if (combined != null) {
                            return combined;
                        }
                    }
                }
                String[] prefSplit = findDerivationalPrefixSplit(lo, englishSet);
                if (prefSplit != null) {
                    String combined = resolveAndConcat(prefSplit[0], resolveEnglishStem(prefSplit[1], englishSet));
                    if (combined != null) {
                        return combined;
                    }
                }
                String[] sufSplit = findDerivationalSuffixSplit(lo, englishSet);
                if (sufSplit != null) {
                    String stemBn = resolveEnglishStem(sufSplit[0], englishSet);
                    String sufBn = derivationalSuffixToBangla(sufSplit[1]);
                    String combined = resolveAndConcat(stemBn, sufBn);
                    if (combined != null) {
                        return combined;
                    }
                }
            }
        }
        ArrayList<Ph> phones = englishToPhonemes(lo);
        if (phones.isEmpty()) {
            return null;
        }
        return phonemesToBangla(phones, lo);
    }

    private static String derivationalSuffixToBangla(String suf) {
        switch (suf) {
            case "able": return "\u09c7\u09ac\u09b2"; // েবল (falls back to এবল after non-consonant)
            case "ible": return "\u09bf\u09ac\u09b2"; // িবল (falls back to ইবল after non-consonant)
            case "ment": return "\u09ae\u09c7\u09a8\u09cd\u099f"; // মেন্ট
            case "ness": return "\u09a8\u09c7\u09b8"; // নেস
            case "less": return "\u09b2\u09c7\u09b8"; // লেস
            case "wise": return "\u0993\u09af\u09bc\u09be\u0987\u099c"; // ওয়াইজ
            case "ware": return "\u0993\u09af\u09bc\u09cd\u09af\u09be\u09b0"; // ওয়্যার
            case "hood": return "\u09b9\u09c1\u09a1"; // হুড
            case "ship": return "\u09b6\u09bf\u09aa"; // শিপ
            case "ally": return "\u09cd\u09af\u09be\u09b2\u09bf"; // ্যালি
            case "ful": return "\u09ab\u09c1\u09b2"; // ফুল
            case "ous": return "\u09be\u09b8"; // াস (falls back to আস)
            case "ive": return "\u09bf\u09ad"; // িভ (falls back to ইভ)
            case "ity": return "\u09bf\u099f\u09bf"; // িটি (falls back to ইটি)
            case "ist": return "\u09bf\u09b8\u09cd\u099f"; // িস্ট (falls back to ইস্ট)
            case "ize":
            case "ise": return "\u09be\u0987\u099c"; // াইজ (falls back to আইজ)
            case "ly": return "\u09b2\u09bf"; // লি
            default: return null;
        }
    }

    private static String resolveAndConcat(String leftBn, String rightBn) {
        if (leftBn == null || leftBn.isEmpty() || rightBn == null || rightBn.isEmpty()) {
            return null;
        }
        char last = leftBn.charAt(leftBn.length() - 1);
        boolean endsCons = isBnConsonantChar(last);
        if ("\u09c7\u09ac\u09b2".equals(rightBn) && !endsCons) {
            return leftBn + "\u098f\u09ac\u09b2";
        }
        if ("\u09bf\u09ac\u09b2".equals(rightBn) && !endsCons) {
            return leftBn + "\u0987\u09ac\u09b2";
        }
        if ("\u09cd\u09af\u09be\u09b2\u09bf".equals(rightBn)
                && (!endsCons || last == '\u09bc' || last == '\u09dc' || last == '\u09dd' || last == '\u09df')) {
            return leftBn + "\u0985\u09cd\u09af\u09be\u09b2\u09bf";
        }
        if ("\u09be\u09b8".equals(rightBn) && !endsCons) {
            return leftBn + "\u09af\u09bc\u09be\u09b8";
        }
        if ("\u09bf\u09ad".equals(rightBn) && !endsCons) {
            return leftBn + "\u0987\u09ad";
        }
        if ("\u09bf\u099f\u09bf".equals(rightBn) && !endsCons) {
            return leftBn + "\u0987\u099f\u09bf";
        }
        if ("\u09bf\u09b8\u09cd\u099f".equals(rightBn) && !endsCons) {
            return leftBn + "\u0987\u09b8\u09cd\u099f";
        }
        if ("\u09be\u0987\u099c".equals(rightBn) && !endsCons) {
            return leftBn + "\u0986\u0987\u099c";
        }
        return leftBn + rightBn;
    }

    private static boolean isKnownLoanWord(String lo) {
        if (GboardRamblerLoanSpell.OVERRIDE.containsKey(lo)
                || GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.containsKey(lo)) {
            return true;
        }
        return !GboardRamblerScriptFix.COLLISION_BANGLA.containsKey(lo)
                && GboardRamblerLoanSpell.loanTableDirect(lo) != null;
    }

    private static boolean isAttestedBanglish(String lo) {
        if (isKnownLoanWord(lo)) {
            return false;
        }
        return (!"rambler".equals(lo) && GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo))
                || GboardRamblerScriptFix.COLLISION_BANGLA.containsKey(lo)
                || GboardRamblerSentenceLang.BN_GRAM.contains(lo)
                || GboardRamblerSentenceLang.CONTEXT.contains(lo)
                || GboardRamblerSentenceLang.BN_CONTENT.contains(lo)
                || GboardRamblerSentenceLang.COLLISION.contains(lo)
                || GboardRamblerSentenceLang.DEMOTION_EXEMPT.contains(lo)
                || GboardRamblerTier1.get(lo) != null
                || GboardRamblerLoanSpell.banglish(lo) != null;
    }

    private static String[] findEnglishCompoundSplit(String lo, Set<String> englishSet) {
        int n = lo.length();
        if (englishSet == null || n < 7) {
            return null;
        }
        String bestLeft = null;
        String bestRight = null;
        int bestScore = -1;
        for (int i = 3; i <= n - 3; i++) {
            int leftLen = i;
            int rightLen = n - i;
            if (Math.max(leftLen, rightLen) < 4) {
                continue;
            }
            String left = lo.substring(0, i);
            String right = lo.substring(i);
            if (BOUND_SUFFIX_NOT_WORD.contains(right)) {
                continue;
            }
            if (!englishSet.contains(left) || !englishSet.contains(right)) {
                continue;
            }
            int score = Math.min(leftLen, rightLen) * 10 + (leftLen >= 4 && rightLen >= 4 ? 20 : 0);
            if (score > bestScore) {
                bestScore = score;
                bestLeft = left;
                bestRight = right;
            }
        }
        return bestLeft != null ? new String[] {bestLeft, bestRight} : null;
    }

    private static String[] findCompoundedInflection(String lo, Set<String> englishSet) {
        int n = lo.length();
        for (String suf : COMP_INFL_SUFFIXES) {
            if (n - suf.length() >= 7 && lo.endsWith(suf)) {
                String base = lo.substring(0, n - suf.length());
                if (findEnglishCompoundSplit(base, englishSet) != null) {
                    return new String[] {base, suf};
                }
            }
        }
        return null;
    }

    private static String[] findDerivationalPrefixSplit(String lo, Set<String> englishSet) {
        int n = lo.length();
        for (String[] pair : EN_DERIV_PREFIXES) {
            String pref = pair[0];
            if (n - pref.length() >= 4 && lo.startsWith(pref)) {
                String stem = lo.substring(pref.length());
                if (englishSet.contains(stem)) {
                    return new String[] {pair[1], stem};
                }
            }
        }
        return null;
    }

    private static String[] findDerivationalSuffixSplit(String lo, Set<String> englishSet) {
        int n = lo.length();
        for (String suf : EN_DERIV_SUFFIXES) {
            if (n - suf.length() >= 4 && lo.endsWith(suf)) {
                String stem = lo.substring(0, n - suf.length());
                if (englishSet.contains(stem)) {
                    return new String[] {stem, suf};
                }
                if (englishSet.contains(stem + "e")) {
                    return new String[] {stem + "e", suf};
                }
            }
        }
        return null;
    }

    private static String[] findInflectedStem(String lo, Set<String> englishSet) {
        if (GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo)) {
            return null;
        }
        if (englishSet != null && !isAttestedBanglish(lo)
                && (findEnglishCompoundSplit(lo, englishSet) != null
                        || findCompoundedInflection(lo, englishSet) != null
                        || findDerivationalPrefixSplit(lo, englishSet) != null)) {
            return null;
        }
        String t1 = GboardRamblerTier1.get(lo);
        String bn = GboardRamblerLoanSpell.banglish(lo);
        int n = lo.length();
        boolean beamChecked = false;
        String beamDecoded = null;
        for (String[] pair : BN_ENCLITIC_SUFFIXES) {
            String sufRom = pair[0];
            String sufBn = pair[1];
            int sufLen = sufRom.length();
            if (n - sufLen < 4 || !lo.endsWith(sufRom)) {
                continue;
            }
            String stem = lo.substring(0, n - sufLen);
            boolean isEn = (englishSet != null && englishSet.contains(stem))
                    || GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.containsKey(stem)
                    || GboardRamblerLoanSpell.OVERRIDE.containsKey(stem)
                    || (stem.length() >= 7 && isEnglishCompoundOrDerived(stem, englishSet));
            if (!isEn) {
                continue;
            }
            if (!beamChecked) {
                beamChecked = true;
                beamDecoded = GboardRamblerPhoneticDecoder.decodeWordBeam(lo, null, null);
            }
            if (t1 != null || bn != null || beamDecoded != null) {
                String stemBn = resolveEnglishStem(stem, englishSet);
                String joined = null;
                if (stemBn != null && !stemBn.isEmpty()) {
                    joined = GboardRamblerPhoneticDecoder.joinSuffix(stemBn, sufRom, sufBn);
                    if (joined == null && "e".equals(sufRom)
                            && !isBnConsonantChar(stemBn.charAt(stemBn.length() - 1))) {
                        joined = stemBn + "\u09af\u09bc\u09c7";
                    }
                }
                if (t1 != null && !t1.equals(joined)) {
                    continue;
                }
                if (bn != null && !bn.equals(joined)) {
                    continue;
                }
                if (beamDecoded != null && !beamDecoded.equals(joined)) {
                    continue;
                }
            }
            return new String[] {stem, sufRom, sufBn};
        }
        return null;
    }

    private static String resolveEnglishStem(String stem, Set<String> englishSet) {
        String s = GboardRamblerLoanSpell.voice2(stem, stem);
        if (s != null) {
            return s;
        }
        s = GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(stem);
        if (s != null) {
            return s;
        }
        s = GboardRamblerLoanSpell.OVERRIDE.get(stem);
        if (s != null) {
            return s;
        }
        if (englishSet != null && !isAttestedBanglish(stem)) {
            String[] comp = findEnglishCompoundSplit(stem, englishSet);
            if (comp != null) {
                String combined = resolveAndConcat(
                        resolveEnglishStem(comp[0], englishSet),
                        resolveEnglishStem(comp[1], englishSet));
                if (combined != null) {
                    return combined;
                }
            }
            String[] prefSplit = findDerivationalPrefixSplit(stem, englishSet);
            if (prefSplit != null) {
                String combined = resolveAndConcat(prefSplit[0], resolveEnglishStem(prefSplit[1], englishSet));
                if (combined != null) {
                    return combined;
                }
            }
        }
        ArrayList<Ph> phones = englishToPhonemes(stem);
        return phones.isEmpty() ? null : phonemesToBangla(phones, stem);
    }

    private static ArrayList<Ph> englishToPhonemes(String w) {
        ArrayList<Ph> out = new ArrayList<>(w.length() + 2);
        int n = w.length();
        int i = 0;

        while (i < n) {
            int rem = n - i;

            // Latinate & derivational English suffixes
            if (i > 0) {
                if (rem == 5 && w.endsWith("stion")) {
                    add(out, "S", false);
                    add(out, "CH", false);
                    add(out, "SCHWA", true);
                    add(out, "N", false);
                    break;
                }
                if (rem == 5 && w.endsWith("ation")) {
                    add(out, "EY", true);
                    add(out, "SH", false);
                    add(out, "SCHWA", true);
                    add(out, "N", false);
                    break;
                }
                if (rem == 4 && w.endsWith("tion")) {
                    add(out, "SH", false);
                    add(out, "SCHWA", true);
                    add(out, "N", false);
                    break;
                }
                if (rem == 4 && w.endsWith("sion")) {
                    add(out, "SH", false);
                    add(out, "SCHWA", true);
                    add(out, "N", false);
                    break;
                }
                if (rem == 4 && w.endsWith("ture")) {
                    add(out, "CH", false);
                    add(out, "AA", true);
                    add(out, "R", false);
                    break;
                }
                if (rem == 4 && w.endsWith("sure")) {
                    boolean afterV = isV(w.charAt(i - 1));
                    add(out, afterV ? "JH" : "SH", false);
                    add(out, "AA", true);
                    add(out, "R", false);
                    break;
                }
                if (rem == 4 && (w.endsWith("tial") || w.endsWith("cial"))) {
                    add(out, "SH", false);
                    add(out, "IY", true);
                    add(out, "AA", true);
                    add(out, "L", false);
                    break;
                }
                if (rem == 4 && (w.endsWith("ious") || w.endsWith("eous"))) {
                    add(out, "IY", true);
                    add(out, "SCHWA", true);
                    add(out, "S", false);
                    break;
                }
                if (rem == 4 && w.endsWith("ment")) {
                    add(out, "M", false);
                    add(out, "EH", true);
                    add(out, "N", false);
                    add(out, "T", false);
                    break;
                }
                if (rem == 4 && w.endsWith("ness")) {
                    add(out, "N", false);
                    add(out, "EH", true);
                    add(out, "S", false);
                    break;
                }
                if (rem == 4 && w.endsWith("less")) {
                    add(out, "L", false);
                    add(out, "EH", true);
                    add(out, "S", false);
                    break;
                }
                if (rem == 3 && w.endsWith("ful")) {
                    add(out, "F", false);
                    add(out, "UH", true);
                    add(out, "L", false);
                    break;
                }
                if (rem == 4 && (w.endsWith("able") || w.endsWith("ible"))) {
                    add(out, w.charAt(i) == 'a' ? "EY" : "IH", true);
                    add(out, "B", false);
                    add(out, "SCHWA", true);
                    add(out, "L", false);
                    break;
                }
                if (rem == 3 && w.endsWith("que")) {
                    add(out, "K", false);
                    break;
                }
                if (rem == 3 && w.endsWith("ing") && n >= 5) {
                    add(out, "IH", true);
                    add(out, "NG", false);
                    break;
                }
                if (rem == 2 && w.endsWith("ed") && n >= 4
                        && !w.endsWith("bed") && !w.endsWith("shed") && !w.endsWith("fled")
                        && !w.endsWith("sled") && !w.endsWith("shred") && !w.endsWith("bred")) {
                    char prev = w.charAt(i - 1);
                    if (prev == 't' || prev == 'd') {
                        add(out, "EH", true);
                        add(out, "D", false);
                    } else {
                        add(out, "D", false);
                    }
                    break;
                }
                if (rem == 3 && w.endsWith("ies") && n >= 4) {
                    add(out, "IY", true);
                    add(out, "JH", false);
                    break;
                }
                if (rem == 2 && w.endsWith("ly") && n >= 4) {
                    add(out, "L", false);
                    add(out, "IY", true);
                    break;
                }
                if (rem == 3 && w.endsWith("les") && !isV(w.charAt(i - 1)) && w.charAt(i - 1) != 'y' && n >= 5) {
                    add(out, "SCHWA", true);
                    add(out, "L", false);
                    add(out, "S", false);
                    break;
                }
                if (rem == 2 && w.endsWith("le") && !isV(w.charAt(i - 1)) && w.charAt(i - 1) != 'y' && n >= 4) {
                    add(out, "SCHWA", true);
                    add(out, "L", false);
                    break;
                }
                if (rem == 2 && w.endsWith("gn") && n >= 4) {
                    add(out, "N", false);
                    break;
                }
            }

            // Consonant digraphs & clusters
            if (rem >= 3 && w.startsWith("sch", i)) {
                boolean soft = i + 3 < n && w.charAt(i + 3) == 'e';
                if (soft) {
                    add(out, "SH", false);
                } else {
                    add(out, "S", false);
                    add(out, "K", false);
                }
                i += 3;
                continue;
            }
            if (rem >= 3 && w.startsWith("tch", i)) {
                add(out, "CH", false);
                i += 3;
                continue;
            }
            if (rem >= 3 && w.startsWith("dge", i)) {
                add(out, "JH", false);
                if (rem == 3 || (rem == 4 && w.charAt(i + 3) == 'd')) {
                    i += 3; // bridge, judge, edge, badge, judged (silent -e)
                } else {
                    i += 2; // widget, gadget, budget, ledger, judges (pronounced 'e')
                }
                continue;
            }
            if (rem >= 3 && w.startsWith("igh", i)) {
                add(out, "AY", true);
                i += 3;
                continue;
            }
            if (rem >= 4 && w.startsWith("ough", i)) {
                add(out, "AO_SHORT", true);
                i += 4;
                continue;
            }
            if (rem >= 4 && w.startsWith("augh", i)) {
                add(out, "AO_SHORT", true);
                i += 4;
                continue;
            }
            if (rem >= 2 && w.startsWith("ck", i)) {
                add(out, "K", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("ph", i)) {
                add(out, "F", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("gh", i)) {
                if (i == 0) {
                    add(out, "G", false);
                }
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("wh", i)) {
                if (i + 2 < n && w.charAt(i + 2) == 'o') {
                    add(out, "HH", false);
                } else {
                    add(out, "HH", false);
                    add(out, "OW", true);
                    add(out, "Y_GLIDE", false);
                }
                i += 2;
                continue;
            }
            if (i == 0 && rem >= 2 && w.startsWith("wr", i)) {
                add(out, "R", false);
                i += 2;
                continue;
            }
            if (i == 0 && rem >= 2 && w.startsWith("kn", i)) {
                add(out, "N", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("qu", i)) {
                if (isShortFollowingI(w, i + 2, n)) {
                    add(out, "K", false);
                    add(out, "UW", true);
                } else if (i + 2 < n && w.charAt(i + 2) == 'o') {
                    add(out, "K", false);
                    add(out, "OW", true);
                    i += 3;
                    continue;
                } else {
                    add(out, "K", false);
                    add(out, "OW", true);
                    add(out, "Y_GLIDE", false);
                }
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("sh", i)) {
                add(out, "SH", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("ch", i)) {
                add(out, "CH", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("th", i)) {
                boolean voiced = i == 0 && ("the".equals(w) || "this".equals(w) || "that".equals(w)
                        || "they".equals(w) || "them".equals(w) || "then".equals(w)
                        || "these".equals(w) || "those".equals(w));
                add(out, voiced ? "DH" : "TH", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("ng", i)) {
                add(out, "NG", false);
                if (isHardNgFollowedByG(w, i, n)) {
                    add(out, "G", false);
                }
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("cc", i)) {
                if (i + 2 < n && isFrontEiy(w.charAt(i + 2))) {
                    add(out, "K", false);
                    add(out, "S", false);
                } else {
                    add(out, "K", false);
                }
                i += 2;
                continue;
            }

            // Vowel digraphs & r-controlled vowels
            if (rem >= 3 && w.startsWith("ear", i)) {
                boolean earCoda = i + 3 == n || isV(w.charAt(i + 3));
                if (earCoda) {
                    add(out, "IY", true);
                    add(out, "AA", true);
                    add(out, "R", false);
                } else {
                    add(out, "AA", true);
                    add(out, "R", false);
                }
                i += 3;
                continue;
            }
            if (rem >= 2 && w.startsWith("ea", i)) {
                if (i + 2 < n && w.charAt(i + 2) == 'd' && rem == 3) {
                    add(out, "EH", true);
                } else {
                    add(out, "IY", true);
                }
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("ee", i)) {
                add(out, "IY", true);
                i += 2;
                continue;
            }
            if (rem >= 2 && (w.startsWith("ai", i) || w.startsWith("ay", i))) {
                add(out, "EY", true);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("ey", i)) {
                if (i + 2 == n) {
                    add(out, "EY", true);
                } else if ("k".equals(i > 0 ? String.valueOf(w.charAt(i - 1)) : "")) {
                    add(out, "IY", true); // keyboard -> কিবোর্ড
                } else {
                    add(out, "EY", true);
                }
                i += 2;
                continue;
            }
            if (rem >= 2 && (w.startsWith("oi", i) || w.startsWith("oy", i))) {
                add(out, "OY", true);
                i += 2;
                continue;
            }
            if (rem >= 2 && (w.startsWith("ou", i) || w.startsWith("ow", i))) {
                boolean isOwEnd = w.startsWith("ow", i) && i > 0 && rem == 2 && !isV(w.charAt(i - 1));
                add(out, isOwEnd ? "OW" : "AW", true);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("oo", i)) {
                boolean shortBook = i + 2 < n && w.charAt(i + 2) == 'k';
                add(out, shortBook ? "UH" : "UW", true);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("oa", i)) {
                add(out, "OW", true);
                i += 2;
                continue;
            }
            if (rem >= 2 && (w.startsWith("au", i) || w.startsWith("aw", i))) {
                add(out, "AO_SHORT", true);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("eu", i)) {
                add(out, "YU", true);
                i += 2;
                continue;
            }
            if (rem >= 2 && (w.startsWith("ue", i) || w.startsWith("ew", i))) {
                boolean needY = i > 0 && "ckmnfpbvdt".indexOf(w.charAt(i - 1)) >= 0;
                if (needY) {
                    add(out, "YU", true);
                } else {
                    add(out, "UW", true);
                }
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("er", i) && (i + 2 == n || !isV(w.charAt(i + 2)))) {
                add(out, "AA", true);
                add(out, "R", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && (w.startsWith("ir", i) || w.startsWith("ur", i))
                    && (i + 2 == n || !isV(w.charAt(i + 2)))) {
                add(out, "AA", true);
                add(out, "R", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("ar", i) && (i + 2 == n || !isV(w.charAt(i + 2)))) {
                add(out, "AA", true);
                add(out, "R", false);
                i += 2;
                continue;
            }
            if (rem >= 2 && w.startsWith("or", i) && (i + 2 == n || !isV(w.charAt(i + 2)))) {
                add(out, "OW", true);
                add(out, "R", false);
                i += 2;
                continue;
            }

            // Double consonants collapse to a single phoneme
            char c = w.charAt(i);
            if (!isV(c) && rem >= 2 && w.charAt(i + 1) == c && "bdfgklmnprstz".indexOf(c) >= 0) {
                i++;
                rem--;
            }

            switch (c) {
                case 'a':
                    if (isLongVCe(w, i, n)) {
                        add(out, "EY", true);
                    } else if (i == n - 1) {
                        add(out, "AA", true);
                    } else if (i + 1 < n && w.charAt(i + 1) == 'l' && (i + 2 == n || !isV(w.charAt(i + 2)))) {
                        boolean shortAll = (i + 2 < n && (w.charAt(i + 2) == 'l' || w.charAt(i + 2) == 'k' || w.charAt(i + 2) == 't'));
                        add(out, shortAll ? "AO_SHORT" : "AA", true);
                    } else {
                        add(out, "AE", true);
                    }
                    break;
                case 'e':
                    if ((i == n - 1 && n >= 3 && !isEOnlyVowelWord(w))
                            || isSilentSuffixE(w, i, n)
                            || isSilentPluralE(w, i, n)) {
                        // silent final -e, silent VCe before derivational suffix, or silent -e before -s (codes, bytes, files)
                    } else if (i + 1 < n && isV(w.charAt(i + 1))) {
                        add(out, "IY", true);
                    } else {
                        add(out, "EH", true);
                    }
                    break;
                case 'i':
                    if (isLongVCe(w, i, n)
                            || (i + 2 < n && w.startsWith("nd", i + 1) && i + 3 == n)
                            || (i + 2 < n && w.startsWith("gn", i + 1) && i + 3 == n)) {
                        add(out, "AY", true);
                    } else {
                        add(out, "IH", true);
                    }
                    break;
                case 'o':
                    if (isLongVCe(w, i, n) || i == n - 1) {
                        add(out, "OW", true);
                    } else {
                        add(out, "AO_SHORT", true);
                    }
                    break;
                case 'u':
                    if (isUhContext(w, i, n)) {
                        add(out, "UH", true);
                    } else if (i + 1 < n && isV(w.charAt(i + 1))) {
                        add(out, "UW", true); // fluency -> ফ্লুয়েন্সি
                    } else if (isOpenSyllableU(w, i, n) || isLongVCe(w, i, n)) {
                        boolean plainUw = i > 0 && "slrj".indexOf(w.charAt(i - 1)) >= 0;
                        add(out, plainUw ? "UW" : "YU", true);
                    } else {
                        add(out, "AH", true);
                    }
                    break;
                case 'y':
                    if (i == 0) {
                        add(out, "Y_GLIDE", false);
                    } else if (isLongVCe(w, i, n)) {
                        add(out, "AY", true); // typed -> টাইপড
                    } else if (i == n - 1 || !isV(w.charAt(i - 1))) {
                        add(out, "IY", true);
                    } else {
                        add(out, "Y_GLIDE", false);
                    }
                    break;
                case 'c':
                    add(out, (i + 1 < n && isFrontEiy(w.charAt(i + 1))) ? "S" : "K", false);
                    break;
                case 'g':
                    add(out, (i + 1 < n && isFrontEiy(w.charAt(i + 1)) && isRomanceSoftG(w, i))
                            ? "JH"
                            : "G", false);
                    break;
                case 'j':
                    add(out, "JH", false);
                    break;
                case 'b':
                    add(out, "B", false);
                    break;
                case 'd':
                    add(out, "D", false);
                    break;
                case 'f':
                    add(out, "F", false);
                    break;
                case 'h':
                    add(out, "HH", false);
                    break;
                case 'k':
                    add(out, "K", false);
                    break;
                case 'l':
                    add(out, "L", false);
                    break;
                case 'm':
                    add(out, "M", false);
                    break;
                case 'n':
                    add(out, "N", false);
                    break;
                case 'p':
                    add(out, "P", false);
                    break;
                case 'q':
                    add(out, "K", false);
                    break;
                case 'r':
                    add(out, "R", false);
                    break;
                case 's':
                    add(out, "S", false);
                    break;
                case 't':
                    add(out, "T", false);
                    break;
                case 'v':
                    add(out, "V", false);
                    break;
                case 'w':
                    if (isShortFollowingI(w, i + 1, n)) {
                        add(out, "UW", true);
                    } else {
                        add(out, "OW", true);
                        add(out, "Y_GLIDE", false);
                    }
                    break;
                case 'x':
                    if (i == 0) {
                        add(out, "JH", false);
                    } else {
                        add(out, "K", false);
                        add(out, "S", false);
                    }
                    break;
                case 'z':
                    add(out, "JH", false);
                    break;
                default:
                    break;
            }
            i++;
        }
        return out;
    }

    private static String phonemesToBangla(ArrayList<Ph> phones, String srcWord) {
        StringBuilder sb = new StringBuilder(phones.size() * 2 + 4);
        int m = phones.size();
        boolean prevConsonant = false;
        boolean prevVowel = false;

        for (int idx = 0; idx < m; idx++) {
            Ph p = phones.get(idx);

            if (!p.isVowel) {
                String bnC = mapConsonant(p.code);
                if (bnC == null) {
                    continue;
                }
                if ("NG".equals(p.code)) {
                    if (srcWord != null && srcWord.endsWith("ngy")
                            && idx + 2 == m && phones.get(idx + 1).isVowel) {
                        sb.append("\u0982\u0997"); // ংগ so trailing -y attaches cleanly (thingy -> থিংগি)
                        prevConsonant = true;
                        prevVowel = false;
                        continue;
                    }
                    sb.append("\u0982"); // ং
                    prevConsonant = false;
                    prevVowel = false;
                    continue;
                }
                if (prevConsonant && idx > 0) {
                    Ph prev = phones.get(idx - 1);
                    if (shouldConjunct(prev.code, p.code, idx + 1 == m, srcWord)) {
                        sb.append('\u09cd');
                    }
                }
                sb.append(bnC);
                prevConsonant = true;
                prevVowel = false;
            } else {
                if ("YU".equals(p.code)) {
                    if (prevConsonant) {
                        sb.append("\u09bf\u0989"); // িউ (accurate -> অ্যাকিউরেট)
                    } else {
                        sb.append("\u0987\u0989"); // ইউ (use -> ইউজ)
                    }
                    prevConsonant = false;
                    prevVowel = true;
                    continue;
                }
                if ("AE".equals(p.code)) {
                    if (prevConsonant) {
                        sb.append("\u09cd\u09af\u09be"); // ্যা
                    } else {
                        if (prevVowel) {
                            sb.append("\u09af\u09bc");
                        }
                        sb.append("\u0985\u09cd\u09af\u09be"); // অ্যা
                    }
                    prevConsonant = false;
                    prevVowel = true;
                    continue;
                }
                if ("AO_SHORT".equals(p.code) || "SCHWA".equals(p.code)) {
                    if (!prevConsonant) {
                        if (prevVowel) {
                            sb.append("\u09af\u09bc");
                        }
                        sb.append('\u0985'); // অ (on, off, option)
                        prevVowel = true;
                    } else {
                        // Closed short English 'o' or unstressed schwa after consonant uses inherent অ
                        prevVowel = false;
                    }
                    prevConsonant = false;
                    continue;
                }
                if ("AW".equals(p.code)) {
                    if (prevConsonant) {
                        sb.append("\u09be\u0989"); // াউ
                    } else {
                        if (prevVowel) {
                            sb.append("\u09af\u09bc");
                        }
                        sb.append("\u0986\u0989"); // আউ (output -> আউটপুট)
                    }
                    prevConsonant = false;
                    prevVowel = true;
                    continue;
                }
                if ("AY".equals(p.code)) {
                    if (prevConsonant) {
                        sb.append("\u09be\u0987"); // াই (typed -> টাইপড)
                    } else {
                        if (prevVowel) {
                            sb.append("\u09af\u09bc");
                        }
                        sb.append("\u0986\u0987"); // আই
                    }
                    prevConsonant = false;
                    prevVowel = true;
                    continue;
                }
                if ("OY".equals(p.code)) {
                    if (prevConsonant) {
                        sb.append("\u09af\u09bc");
                    } else {
                        sb.append("\u0985\u09af\u09bc");
                    }
                    prevConsonant = false;
                    prevVowel = true;
                    continue;
                }

                if (prevConsonant) {
                    sb.append(mapMatra(p.code));
                } else {
                    boolean suppressUwGlide = prevVowel
                            && ("IH".equals(p.code) || "IY".equals(p.code))
                            && idx > 0
                            && "UW".equals(phones.get(idx - 1).code);
                    if (prevVowel && !suppressUwGlide) {
                        sb.append("\u09af\u09bc"); // glide য় (NFC) between vowels (fluency -> ফ্লুয়েন্সি)
                    }
                    sb.append(mapIndepVowel(p.code));
                }
                prevConsonant = false;
                prevVowel = true;
            }
        }
        return sb.toString();
    }

    private static boolean shouldConjunct(String c1, String c2, boolean c2AtWordEnd, String srcWord) {
        if ("Y_GLIDE".equals(c1) || "Y_GLIDE".equals(c2)) {
            return false;
        }
        // Final plural -s after consonants in loanwords is separate স (নাম্বারস, রাম্বলারস, কিবোর্ডস)
        if (c2AtWordEnd && "S".equals(c2) && !"K".equals(c1)) {
            return false;
        }
        // Past tense -d after p/k stays ড without virama (টাইপড, ক্লিকড)
        if (c2AtWordEnd && "D".equals(c2) && ("P".equals(c1) || "K".equals(c1) || "R".equals(c1))) {
            return false;
        }
        // Onset clusters Cr, Cl
        if ("R".equals(c2) && "PBTDKGVF".indexOf(c1.charAt(0)) >= 0) {
            return true;
        }
        if ("L".equals(c2) && "PBGKFVS".contains(c1)) {
            return true;
        }
        // Reph r+C (except r+S at word end caught above)
        if ("R".equals(c1) && !"R".equals(c2) && !"HH".equals(c2)) {
            return true;
        }
        // s + stop/nasal/f
        if ("S".equals(c1) && ("P".equals(c2) || "T".equals(c2) || "K".equals(c2)
                || "M".equals(c2) || "N".equals(c2) || "F".equals(c2))) {
            return true;
        }
        // Nasal + homorganic stop / s / z
        if ("M".equals(c1) && ("P".equals(c2) || "B".equals(c2) || "F".equals(c2))) {
            return true;
        }
        if ("N".equals(c1) && ("T".equals(c2) || "D".equals(c2) || "TH".equals(c2)
                || "DH".equals(c2) || "JH".equals(c2) || "CH".equals(c2)
                || "S".equals(c2) || "K".equals(c2) || "G".equals(c2))) {
            return true;
        }
        // kt, ks, pt, gd, st
        if ("K".equals(c1) && ("T".equals(c2) || "S".equals(c2))) {
            return true;
        }
        if ("P".equals(c1) && "T".equals(c2) && !c2AtWordEnd) {
            return true;
        }
        return false;
    }

    private static String mapConsonant(String c) {
        switch (c) {
            case "B": return "\u09ac"; // ব
            case "CH": return "\u099a"; // চ
            case "D": return "\u09a1"; // ড
            case "DH": return "\u09a6"; // দ
            case "F": return "\u09ab"; // ফ
            case "G": return "\u0997"; // গ
            case "HH": return "\u09b9"; // হ
            case "JH": return "\u099c"; // জ
            case "K": return "\u0995"; // ক
            case "L": return "\u09b2"; // ল
            case "M": return "\u09ae"; // ম
            case "N": return "\u09a8"; // ন
            case "P": return "\u09aa"; // প
            case "R": return "\u09b0"; // র
            case "S": return "\u09b8"; // স
            case "SH": return "\u09b6"; // শ
            case "T": return "\u099f"; // ট
            case "TH": return "\u09a5"; // থ
            case "V": return "\u09ad"; // ভ
            case "Y_GLIDE": return "\u09af\u09bc"; // য় (NFC)
            case "NG": return "\u0982";
            default: return null;
        }
    }

    private static String mapMatra(String v) {
        switch (v) {
            case "AA":
            case "AH": return "\u09be"; // া
            case "EH":
            case "EY": return "\u09c7"; // ে
            case "IH":
            case "IY": return "\u09bf"; // ি
            case "OW": return "\u09cb"; // ো
            case "UH":
            case "UW": return "\u09c1"; // ু
            default: return "";
        }
    }

    private static String mapIndepVowel(String v) {
        switch (v) {
            case "AA":
            case "AH": return "\u0986"; // আ
            case "EH":
            case "EY": return "\u098f"; // এ
            case "IH":
            case "IY": return "\u0987"; // ই
            case "OW": return "\u0993"; // ও
            case "UH":
            case "UW": return "\u0989"; // উ
            default: return "\u0985";
        }
    }

    private static void add(ArrayList<Ph> list, String code, boolean isVowel) {
        list.add(new Ph(code, isVowel));
    }

    private static boolean isShortFollowingI(String w, int iIdx, int n) {
        if (iIdx >= n || w.charAt(iIdx) != 'i') {
            return false;
        }
        // Long /aɪ/ contexts (wide, wire, wife, wipe, wine, wise, wild, quiet, quite, require)
        // must keep OW+Y_GLIDE (ওয়াইড, ওয়াইফ, ওয়াইজ), NOT UW (উয়আইড).
        if (isLongVCe(w, iIdx, n)) {
            return false;
        }
        if (iIdx + 2 < n && (w.startsWith("ld", iIdx + 1) || w.startsWith("re", iIdx + 1))) {
            return false;
        }
        if (iIdx + 1 < n && isV(w.charAt(iIdx + 1))) {
            return false;
        }
        return true;
    }

    private static boolean isLongVCe(String w, int i, int n) {
        if (i + 2 >= n || isV(w.charAt(i + 1)) || w.charAt(i + 2) != 'e') {
            return false;
        }
        // Exempt unstressed Latinate -ive/-ice/-ite suffixes (active, service, notice, definite)
        if (w.charAt(i) == 'i' && n >= 6) {
            char mid = w.charAt(i + 1);
            if ((mid == 'v' || mid == 'c') && (i + 3 == n || (i + 4 == n && w.charAt(i + 3) == 's'))) {
                return false;
            }
            if (mid == 't' && n >= 7 && i + 3 == n) {
                return false;
            }
        }
        if (i + 3 == n) {
            return true;
        }
        // Handle -es, -ed, -er, -ly, -ful, -less, -ment, -ness after silent -e
        return (i + 4 == n && (w.charAt(i + 3) == 's' || w.charAt(i + 3) == 'd' || w.charAt(i + 3) == 'r'))
                || (i + 5 == n && w.endsWith("ly"))
                || (i + 6 == n && w.endsWith("ful"))
                || (i + 7 == n && (w.endsWith("less") || w.endsWith("ment") || w.endsWith("ness")));
    }

    private static boolean isSilentPluralE(String w, int i, int n) {
        if (i < 2 || i + 2 != n || w.charAt(n - 1) != 's' || isV(w.charAt(i - 1))) {
            return false;
        }
        char prev = w.charAt(i - 1);
        // Sibilants pronounce -es (boxes, faces, pages, cases, pushes, matches)
        if (prev == 's' || prev == 'x' || prev == 'z' || prev == 'c' || prev == 'g') {
            return false;
        }
        if (prev == 'h' && i >= 2 && (w.charAt(i - 2) == 's' || w.charAt(i - 2) == 'c')) {
            return false;
        }
        return true;
    }

    private static boolean isSilentSuffixE(String w, int i, int n) {
        if (i < 2 || i + 2 >= n || isV(w.charAt(i - 1))) {
            return false;
        }
        return (i + 3 == n && w.endsWith("ly"))
                || (i + 4 == n && w.endsWith("ful"))
                || (i + 5 == n && (w.endsWith("ment") || w.endsWith("ness") || w.endsWith("less")));
    }

    private static boolean isOpenSyllableU(String w, int i, int n) {
        if (i + 2 >= n) {
            return false;
        }
        return !isV(w.charAt(i + 1)) && isV(w.charAt(i + 2));
    }

    private static boolean isUhContext(String w, int i, int n) {
        if (i > 0 && i + 1 < n && w.charAt(i - 1) == 'p' && w.charAt(i + 1) == 't') {
            return true; // put, output, input
        }
        if (i > 0 && i + 2 < n && w.charAt(i - 1) == 'p' && w.startsWith("ll", i + 1)) {
            return true;
        }
        if (i > 0 && i + 2 < n && w.charAt(i - 1) == 'p' && w.startsWith("sh", i + 1)) {
            return true;
        }
        return false;
    }

    /**
     * Returns true when {@code ng} at {@code i} represents hard {@code /ŋɡ/} (e.g. {@code finger},
     * {@code linger}, {@code hunger}, {@code hungry}, {@code anger}, {@code angry}, {@code longer},
     * {@code single}, {@code english}, {@code mango}) rather than bare {@code /ŋ/}.
     */
    private static boolean isHardNgFollowedByG(String w, int i, int n) {
        if (i + 2 >= n) {
            return false;
        }
        char after = w.charAt(i + 2);
        if (after == 'r' || after == 'l') {
            return true; // angry, hungry, english, single, angle, jungle, mingle
        }
        return w.startsWith("finger")
                || w.startsWith("linger")
                || w.startsWith("hunger")
                || w.startsWith("anger")
                || w.startsWith("longer")
                || w.startsWith("longest")
                || w.startsWith("stronger")
                || w.startsWith("strongest")
                || w.startsWith("younger")
                || w.startsWith("youngest")
                || w.startsWith("monger")
                || w.startsWith("mango")
                || w.startsWith("tango")
                || w.startsWith("bingo")
                || w.startsWith("lingo")
                || w.startsWith("django")
                || w.startsWith("mongo")
                || w.startsWith("hungary");
    }

    /**
     * Returns true when {@code g} before {@code e/i/y} is a Romance soft-G ({@code /dʒ/} -> জ,
     * e.g. {@code forge}, {@code page}, {@code giant}, {@code suggest}), and false for Germanic /
     * everyday hard-G ({@code /g/} -> গ, e.g. {@code target}, {@code begin}, {@code burger},
     * {@code hamburger}, {@code get}, {@code give}, {@code gear}, {@code girl}, {@code gift},
     * {@code eager}, {@code tiger}, {@code forget}, {@code forgive}, {@code together}, and
     * doubled {@code gg} such as {@code trigger}, {@code debugger}, {@code logger}, {@code bigger},
     * {@code dagger}, {@code stagger}).
     */
    private static boolean isRomanceSoftG(String w, int i) {
        // Doubled 'gg' (collapsed one step earlier so w.charAt(i - 1) == 'g') is hard /g/
        // in Germanic words (trigger, debugger, logger, bigger, dagger, stagger, giggle),
        // except Romance suggest* and exagger*.
        if (i > 0 && w.charAt(i - 1) == 'g') {
            return w.startsWith("suggest") || w.startsWith("exagger");
        }
        if (i == 0 && (w.startsWith("get") || w.startsWith("giv") || w.startsWith("gir")
                || w.startsWith("gif") || w.startsWith("gea") || w.startsWith("gig")
                || w.startsWith("git") || w.startsWith("gee") || w.startsWith("gey")
                || w.startsWith("gid") || w.startsWith("gil") || w.startsWith("gim")
                || w.startsWith("giz"))) {
            return false;
        }
        // Non-initial Germanic hard-G stems (note: "forge" stays true -> soft জ!)
        if (w.startsWith("target")
                || w.startsWith("retarget")
                || w.startsWith("begin")
                || w.startsWith("burger")
                || w.contains("burger")
                || w.startsWith("eager")
                || w.startsWith("tiger")
                || w.startsWith("forget")
                || w.startsWith("unforget")
                || w.startsWith("forgiv")
                || w.startsWith("together")
                || w.startsWith("altogether")
                || w.startsWith("lager")
                || w.startsWith("meager")
                || w.startsWith("auger")
                || w.startsWith("beget")
                || w.startsWith("misgiv")
                || w.startsWith("regift")) {
            return false;
        }
        // Compound stems containing hard-G gear/gift (e.g. headgear, switchgear, gearbox)
        if (w.startsWith("gear", i) || w.startsWith("gift", i)) {
            return false;
        }
        return true;
    }

    private static boolean isEOnlyVowelWord(String w) {
        int n = w.length();
        for (int k = 0; k < n - 1; k++) {
            if (isV(w.charAt(k))) {
                return false;
            }
        }
        return n > 0 && w.charAt(n - 1) == 'e';
    }

    private static boolean isFrontEiy(char c) {
        return c == 'e' || c == 'i' || c == 'y';
    }

    private static boolean isV(char c) {
        return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u';
    }

    private static boolean isAsciiLower(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 'a' || c > 'z') {
                return false;
            }
        }
        return true;
    }

    private static boolean isBnConsonantChar(char c) {
        return (c >= '\u0995' && c <= '\u09b9') || (c >= '\u09dc' && c <= '\u09df') || c == '\u09bc';
    }
}
