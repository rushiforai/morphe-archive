package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringMap;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Rule-based English Grapheme-to-Phoneme (G2P) to Bangladeshi Bengali phonological converter.
 * Handles arbitrary unseen English words as well as {@code <English stem> + <Bengali suffix>} hybrids.
 */
public final class GboardRamblerEnglishG2P {
    private static final String[][] BN_ENCLITIC_SUFFIXES = {
            {"gulote", "গুলোতে"}, {"guloke", "গুলোকে"}, {"gulor", "গুলোর"}, {"gulo", "গুলো"}, {"gula", "গুলা"},
            {"take", "টাকে"}, {"tate", "টাতে"}, {"tar", "টার"}, {"tai", "টাই"}, {"tao", "টাও"},
            {"ta", "টা"}, {"ti", "টি"}, {"ke", "কে"}, {"te", "তে"}, {"er", "ের"}, {"ra", "রা"}, {"r", "র"}, {"e", "ে"}
    };

    private static final String[][] EN_DERIV_PREFIXES = {
            {"under", "\u0986\u09a8\u09cd\u09a1\u09be\u09b0"}, {"multi", "\u09ae\u09be\u09b2\u09cd\u099f\u09bf"},
            {"super", "\u09b8\u09c1\u09aa\u09be\u09b0"}, {"inter", "\u0987\u09a8\u09cd\u099f\u09be\u09b0"},
            {"micro", "\u09ae\u09be\u0987\u0995\u09cd\u09b0\u09cb"}, {"macro", "\u09ae\u09cd\u09af\u09be\u0995\u09cd\u09b0\u09cb"},
            {"ultra", "\u0986\u09b2\u09cd\u099f\u09cd\u09b0\u09be"}, {"cyber", "\u09b8\u09be\u0987\u09ac\u09be\u09b0"},
            {"pseudo", "\u09b8\u09bf\u0989\u09a1\u09cb"}, {"anti", "\u0985\u09cd\u09af\u09be\u09a8\u09cd\u099f\u09bf"},
            {"auto", "\u0985\u099f\u09cb"}, {"over", "\u0993\u09ad\u09be\u09b0"}, {"post", "\u09aa\u09cb\u09b8\u09cd\u099f"},
            {"meta", "\u09ae\u09c7\u099f\u09be"}, {"semi", "\u09b8\u09c7\u09ae\u09bf"}, {"tele", "\u099f\u09c7\u09b2\u09bf"},
            {"mini", "\u09ae\u09bf\u09a8\u09bf"}, {"mega", "\u09ae\u09c7\u0997\u09be"}, {"dis", "\u09a1\u09bf\u09b8"},
            {"mis", "\u09ae\u09bf\u09b8"}, {"pre", "\u09aa\u09cd\u09b0\u09bf"}, {"non", "\u09a8\u09a8"},
            {"sub", "\u09b8\u09be\u09ac"}, {"un", "\u0986\u09a8"}, {"re", "\u09b0\u09bf"}
    };

    private static final String[] EN_DERIV_SUFFIXES = {
            "able", "ible", "ment", "ness", "less", "wise", "ware", "hood", "ship",
            "ally", "ful", "ous", "ive", "ity", "ist", "ize", "ise", "ly"
    };
    private static final String[] COMP_INFL_SUFFIXES = {"ings", "ing", "ed", "es", "s", "er", "ly"};
    private static final String[] EN_MORPH_SUFFIXES = {
            "tion", "tions", "sion", "sions", "cious", "tious", "ment", "ments",
            "ness", "izing", "ising", "ized", "ised"
    };
    private static final Set<String> BOUND_SUFFIX_NOT_WORD = Collections.unmodifiableSet(stringSet(
            "ing", "ers", "est", "ish", "ism", "ist", "ize", "ise", "ous", "ive", "ary", "ory",
            "ity", "ion", "ment", "ness", "less", "able", "ible", "tion", "sion"));

    private static final Map<String, String> DERIV_SUF_BN = stringMap(
            "able", "\u09c7\u09ac\u09b2", "ible", "\u09bf\u09ac\u09b2", "ment", "\u09ae\u09c7\u09a8\u09cd\u099f",
            "ness", "\u09a8\u09c7\u09b8", "less", "\u09b2\u09c7\u09b8", "wise", "\u0993\u09af\u09bc\u09be\u0987\u099c",
            "ware", "\u0993\u09af\u09bc\u09cd\u09af\u09be\u09b0", "hood", "\u09b9\u09c1\u09a1",
            "ship", "\u09b6\u09bf\u09aa", "ally", "\u09cd\u09af\u09be\u09b2\u09bf", "ful", "\u09ab\u09c1\u09b2",
            "ous", "\u09be\u09b8", "ive", "\u09bf\u09ad", "ity", "\u09bf\u099f\u09bf", "ist", "\u09bf\u09b8\u09cd\u099f",
            "ize", "\u09be\u0987\u099c", "ise", "\u09be\u0987\u099c", "ly", "\u09b2\u09bf");
    private static final Map<String, String> NON_CONS_SUF_FALLBACK = stringMap(
            "\u09c7\u09ac\u09b2", "\u098f\u09ac\u09b2", "\u09bf\u09ac\u09b2", "\u0987\u09ac\u09b2",
            "\u09be\u09b8", "\u09af\u09bc\u09be\u09b8", "\u09bf\u09ad", "\u0987\u09ad",
            "\u09bf\u099f\u09bf", "\u0987\u099f\u09bf", "\u09bf\u09b8\u09cd\u099f", "\u0987\u09b8\u09cd\u099f",
            "\u09be\u0987\u099c", "\u0986\u0987\u099c");

    private static final Set<String> VOWEL_PHONES = stringSet(
            "AA", "AE", "AH", "AO_SHORT", "AW", "AY", "EH", "EY", "IH", "IY", "OW", "OY", "SCHWA", "UH", "UW", "YU");
    private static final Map<String, String> CONS_BN = stringMap(
            "B", "\u09ac", "CH", "\u099a", "D", "\u09a1", "DH", "\u09a6", "F", "\u09ab",
            "G", "\u0997", "HH", "\u09b9", "JH", "\u099c", "K", "\u0995", "L", "\u09b2",
            "M", "\u09ae", "N", "\u09a8", "P", "\u09aa", "R", "\u09b0", "S", "\u09b8",
            "SH", "\u09b6", "T", "\u099f", "TH", "\u09a5", "V", "\u09ad", "Y_GLIDE", "\u09af\u09bc", "NG", "\u0982");
    private static final Map<String, String> MATRA_BN = stringMap(
            "AA", "\u09be", "AH", "\u09be", "EH", "\u09c7", "EY", "\u09c7",
            "IH", "\u09bf", "IY", "\u09bf", "OW", "\u09cb", "UH", "\u09c1", "UW", "\u09c1");
    private static final Map<String, String> INDEP_VOWEL_BN = stringMap(
            "AA", "\u0986", "AH", "\u0986", "EH", "\u098f", "EY", "\u098f",
            "IH", "\u0987", "IY", "\u0987", "OW", "\u0993", "UH", "\u0989", "UW", "\u0989");
    private static final Set<String> VOICED_TH_WORDS = stringSet("the", "this", "that", "they", "them", "then", "these", "those");
    private static final String[] HARD_NG_I2 = {
            "finger", "linger", "hunger", "longer", "longest", "monger", "mango", "tango", "bingo", "lingo", "mongo", "hungary"};
    private static final String[] HARD_G_INIT = {
            "get", "giv", "gir", "gif", "gea", "gig", "git", "gee", "gey", "gid", "gil", "gim", "giz"};
    private static final String[] HARD_G_STEMS = {
            "target", "retarget", "begin", "burger", "eager", "tiger", "forget", "unforget", "forgiv",
            "together", "altogether", "lager", "meager", "auger", "beget", "misgiv", "regift"};

    private GboardRamblerEnglishG2P() {}

    public static boolean isEnglishOrInflected(String lo, Set<String> englishSet) {
        if (!isAsciiLower(lo)) return false;
        if (englishSet != null && englishSet.contains(lo)) return true;
        return findInflectedStem(lo, englishSet) != null || isEnglishCompoundOrDerived(lo, englishSet);
    }

    public static boolean isEnglishCompoundOrDerived(String lo, Set<String> englishSet) {
        if (!isAsciiLower(lo) || englishSet == null || lo.length() < 6 || isAttestedBanglish(lo)) return false;
        return findEnglishCompoundSplit(lo, englishSet) != null
                || findCompoundedInflection(lo, englishSet) != null
                || findDerivationalPrefixSplit(lo, englishSet) != null
                || findDerivationalSuffixSplit(lo, englishSet) != null;
    }

    public static boolean looksLikeEnglishMorphology(String lo) {
        if (!isAsciiLower(lo) || lo.length() < 6 || isAttestedBanglish(lo)
                || GboardRamblerSentenceLang.BN_DIGRAPH.matcher(lo).find()) return false;
        if (lo.length() >= 7 && (lo.endsWith("able") || lo.endsWith("ible"))) return true;
        for (String s : EN_MORPH_SUFFIXES) if (lo.endsWith(s)) return true;
        return false;
    }

    public static String transliterate(String lo, Set<String> englishSet) {
        if (!isAsciiLower(lo)) return null;
        if (englishSet == null || !englishSet.contains(lo)) {
            String[] split = findInflectedStem(lo, englishSet);
            if (split != null) {
                String stemBn = resolveEnglishStem(split[0], englishSet);
                if (stemBn != null && !stemBn.isEmpty()) {
                    String joined = GboardRamblerPhoneticDecoder.joinSuffix(stemBn, split[1], split[2]);
                    if (joined != null) return joined;
                    if ("e".equals(split[1]) && !isBnConsonantChar(stemBn.charAt(stemBn.length() - 1))) {
                        return stemBn + "\u09af\u09bc\u09c7";
                    }
                }
            }
            if (englishSet != null && !isAttestedBanglish(lo)) {
                String[] comp = findEnglishCompoundSplit(lo, englishSet);
                if (comp != null) {
                    String c = resolveAndConcat(resolveEnglishStem(comp[0], englishSet), resolveEnglishStem(comp[1], englishSet));
                    if (c != null) return c;
                }
                String[] compInfl = findCompoundedInflection(lo, englishSet);
                if (compInfl != null) {
                    String[] baseComp = findEnglishCompoundSplit(compInfl[0], englishSet);
                    if (baseComp != null) {
                        String c = resolveAndConcat(
                                resolveEnglishStem(baseComp[0], englishSet),
                                resolveEnglishStem(baseComp[1] + compInfl[1], englishSet));
                        if (c != null) return c;
                    }
                }
                String[] pref = findDerivationalPrefixSplit(lo, englishSet);
                if (pref != null) {
                    String c = resolveAndConcat(pref[0], resolveEnglishStem(pref[1], englishSet));
                    if (c != null) return c;
                }
                String[] suf = findDerivationalSuffixSplit(lo, englishSet);
                if (suf != null) {
                    String c = resolveAndConcat(resolveEnglishStem(suf[0], englishSet), DERIV_SUF_BN.get(suf[1]));
                    if (c != null) return c;
                }
            }
        }
        ArrayList<String> phones = englishToPhonemes(lo);
        return phones.isEmpty() ? null : phonemesToBangla(phones, lo);
    }

    private static String resolveAndConcat(String leftBn, String rightBn) {
        if (leftBn == null || leftBn.isEmpty() || rightBn == null || rightBn.isEmpty()) return null;
        char last = leftBn.charAt(leftBn.length() - 1);
        boolean endsCons = isBnConsonantChar(last);
        if ("\u09cd\u09af\u09be\u09b2\u09bf".equals(rightBn)
                && (!endsCons || last == '\u09bc' || last == '\u09dc' || last == '\u09dd' || last == '\u09df')) {
            return leftBn + "\u0985\u09cd\u09af\u09be\u09b2\u09bf";
        }
        if (!endsCons) {
            String fb = NON_CONS_SUF_FALLBACK.get(rightBn);
            if (fb != null) return leftBn + fb;
        }
        return leftBn + rightBn;
    }

    private static boolean isKnownLoanWord(String lo) {
        return GboardRamblerLoanSpell.OVERRIDE.containsKey(lo)
                || GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.containsKey(lo)
                || (!GboardRamblerScriptFix.COLLISION_BANGLA.containsKey(lo)
                        && GboardRamblerLoanSpell.loanTableDirect(lo) != null);
    }

    private static boolean isAttestedBanglish(String lo) {
        if (isKnownLoanWord(lo)) return false;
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
        if (englishSet == null || n < 7) return null;
        String bestLeft = null, bestRight = null;
        int bestScore = -1;
        for (int i = 3; i <= n - 3; i++) {
            int leftLen = i, rightLen = n - i;
            if (Math.max(leftLen, rightLen) < 4) continue;
            String left = lo.substring(0, i), right = lo.substring(i);
            if (BOUND_SUFFIX_NOT_WORD.contains(right) || !englishSet.contains(left) || !englishSet.contains(right)) continue;
            int score = Math.min(leftLen, rightLen) * 10 + (leftLen >= 4 && rightLen >= 4 ? 20 : 0);
            if (score > bestScore) { bestScore = score; bestLeft = left; bestRight = right; }
        }
        return bestLeft != null ? new String[]{bestLeft, bestRight} : null;
    }

    private static String[] findCompoundedInflection(String lo, Set<String> englishSet) {
        int n = lo.length();
        for (String suf : COMP_INFL_SUFFIXES) {
            if (n - suf.length() >= 7 && lo.endsWith(suf)) {
                String base = lo.substring(0, n - suf.length());
                if (findEnglishCompoundSplit(base, englishSet) != null) return new String[]{base, suf};
            }
        }
        return null;
    }

    private static String[] findDerivationalPrefixSplit(String lo, Set<String> englishSet) {
        int n = lo.length();
        for (String[] pair : EN_DERIV_PREFIXES) {
            if (n - pair[0].length() >= 4 && lo.startsWith(pair[0])) {
                String stem = lo.substring(pair[0].length());
                if (englishSet.contains(stem)) return new String[]{pair[1], stem};
            }
        }
        return null;
    }

    private static String[] findDerivationalSuffixSplit(String lo, Set<String> englishSet) {
        int n = lo.length();
        for (String suf : EN_DERIV_SUFFIXES) {
            if (n - suf.length() >= 4 && lo.endsWith(suf)) {
                String stem = lo.substring(0, n - suf.length());
                if (englishSet.contains(stem)) return new String[]{stem, suf};
                if (englishSet.contains(stem + "e")) return new String[]{stem + "e", suf};
            }
        }
        return null;
    }

    private static String[] findInflectedStem(String lo, Set<String> englishSet) {
        if (GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo)) return null;
        if (englishSet != null && !isAttestedBanglish(lo)
                && (findEnglishCompoundSplit(lo, englishSet) != null
                        || findCompoundedInflection(lo, englishSet) != null
                        || findDerivationalPrefixSplit(lo, englishSet) != null)) return null;
        String t1 = GboardRamblerTier1.get(lo), bn = GboardRamblerLoanSpell.banglish(lo), beamDecoded = null;
        int n = lo.length();
        boolean beamChecked = false;
        for (String[] pair : BN_ENCLITIC_SUFFIXES) {
            String sufRom = pair[0], sufBn = pair[1];
            int sufLen = sufRom.length();
            if (n - sufLen < 4 || !lo.endsWith(sufRom)) continue;
            String stem = lo.substring(0, n - sufLen);
            boolean isEn = (englishSet != null && englishSet.contains(stem))
                    || GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.containsKey(stem)
                    || GboardRamblerLoanSpell.OVERRIDE.containsKey(stem)
                    || (stem.length() >= 7 && isEnglishCompoundOrDerived(stem, englishSet));
            if (!isEn) continue;
            if (!beamChecked) {
                beamChecked = true;
                beamDecoded = GboardRamblerPhoneticDecoder.decodeWordBeam(lo, null, null);
            }
            if (t1 != null || bn != null || beamDecoded != null) {
                String stemBn = resolveEnglishStem(stem, englishSet), joined = null;
                if (stemBn != null && !stemBn.isEmpty()) {
                    joined = GboardRamblerPhoneticDecoder.joinSuffix(stemBn, sufRom, sufBn);
                    if (joined == null && "e".equals(sufRom) && !isBnConsonantChar(stemBn.charAt(stemBn.length() - 1))) {
                        joined = stemBn + "\u09af\u09bc\u09c7";
                    }
                }
                if ((t1 != null && !t1.equals(joined)) || (bn != null && !bn.equals(joined))
                        || (beamDecoded != null && !beamDecoded.equals(joined))) continue;
            }
            return new String[]{stem, sufRom, sufBn};
        }
        return null;
    }

    private static String resolveEnglishStem(String stem, Set<String> englishSet) {
        String s = GboardRamblerLoanSpell.voice2(stem, stem);
        if (s != null) return s;
        s = GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(stem);
        if (s != null) return s;
        s = GboardRamblerLoanSpell.OVERRIDE.get(stem);
        if (s != null) return s;
        if (englishSet != null && !isAttestedBanglish(stem)) {
            String[] comp = findEnglishCompoundSplit(stem, englishSet);
            if (comp != null) {
                String c = resolveAndConcat(resolveEnglishStem(comp[0], englishSet), resolveEnglishStem(comp[1], englishSet));
                if (c != null) return c;
            }
            String[] pref = findDerivationalPrefixSplit(stem, englishSet);
            if (pref != null) {
                String c = resolveAndConcat(pref[0], resolveEnglishStem(pref[1], englishSet));
                if (c != null) return c;
            }
        }
        ArrayList<String> phones = englishToPhonemes(stem);
        return phones.isEmpty() ? null : phonemesToBangla(phones, stem);
    }

    private static void emit(ArrayList<String> out, String... phones) {
        Collections.addAll(out, phones);
    }

    private static ArrayList<String> englishToPhonemes(String w) {
        ArrayList<String> out = new ArrayList<>(w.length() + 2);
        int n = w.length(), i = 0;
        while (i < n) {
            int rem = n - i;
            if (i > 0) {
                if (rem == 5 && w.endsWith("stion")) { emit(out, "S", "CH", "SCHWA", "N"); break; }
                if (rem == 5 && w.endsWith("ation")) { emit(out, "EY", "SH", "SCHWA", "N"); break; }
                if (rem == 4 && (w.endsWith("tion") || w.endsWith("sion"))) { emit(out, "SH", "SCHWA", "N"); break; }
                if (rem == 4 && w.endsWith("ture")) { emit(out, "CH", "AA", "R"); break; }
                if (rem == 4 && w.endsWith("sure")) { emit(out, isV(w.charAt(i - 1)) ? "JH" : "SH", "AA", "R"); break; }
                if (rem == 4 && (w.endsWith("tial") || w.endsWith("cial"))) { emit(out, "SH", "IY", "AA", "L"); break; }
                if (rem == 4 && (w.endsWith("ious") || w.endsWith("eous"))) { emit(out, "IY", "SCHWA", "S"); break; }
                if (rem == 4 && w.endsWith("ment")) { emit(out, "M", "EH", "N", "T"); break; }
                if (rem == 4 && w.endsWith("ness")) { emit(out, "N", "EH", "S"); break; }
                if (rem == 4 && w.endsWith("less")) { emit(out, "L", "EH", "S"); break; }
                if (rem == 3 && w.endsWith("ful")) { emit(out, "F", "UH", "L"); break; }
                if (rem == 4 && (w.endsWith("able") || w.endsWith("ible"))) { emit(out, w.charAt(i) == 'a' ? "EY" : "IH", "B", "SCHWA", "L"); break; }
                if (rem == 3 && w.endsWith("que")) { out.add("K"); break; }
                if (rem == 3 && w.endsWith("ing") && n >= 5) { emit(out, "IH", "NG"); break; }
                if (rem == 2 && w.endsWith("ed") && n >= 4
                        && !w.endsWith("bed") && !w.endsWith("shed") && !w.endsWith("fled")
                        && !w.endsWith("sled") && !w.endsWith("shred") && !w.endsWith("bred")) {
                    char prev = w.charAt(i - 1);
                    if (prev == 't' || prev == 'd') emit(out, "EH", "D"); else out.add("D");
                    break;
                }
                if (rem == 3 && w.endsWith("ies") && n >= 4) { emit(out, "IY", "JH"); break; }
                if (rem == 2 && w.endsWith("ly") && n >= 4) { emit(out, "L", "IY"); break; }
                if (rem == 3 && w.endsWith("les") && !isV(w.charAt(i - 1)) && w.charAt(i - 1) != 'y' && n >= 5) { emit(out, "SCHWA", "L", "S"); break; }
                if (rem == 2 && w.endsWith("le") && !isV(w.charAt(i - 1)) && w.charAt(i - 1) != 'y' && n >= 4) { emit(out, "SCHWA", "L"); break; }
                if (rem == 2 && w.endsWith("gn") && n >= 4) { out.add("N"); break; }
            }

            if (rem >= 3 && w.startsWith("sch", i)) {
                if (i + 3 < n && w.charAt(i + 3) == 'e') out.add("SH"); else emit(out, "S", "K");
                i += 3; continue;
            }
            if (rem >= 3 && w.startsWith("tch", i)) { out.add("CH"); i += 3; continue; }
            if (rem >= 3 && w.startsWith("dge", i)) {
                out.add("JH");
                i += (rem == 3 || (rem == 4 && w.charAt(i + 3) == 'd')) ? 3 : 2;
                continue;
            }
            if (rem >= 3 && w.startsWith("igh", i)) { out.add("AY"); i += 3; continue; }
            if (rem >= 4 && (w.startsWith("ough", i) || w.startsWith("augh", i))) { out.add("AO_SHORT"); i += 4; continue; }
            if (rem >= 2 && w.startsWith("ck", i)) { out.add("K"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("ph", i)) { out.add("F"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("gh", i)) { if (i == 0) out.add("G"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("wh", i)) {
                if (i + 2 < n && w.charAt(i + 2) == 'o') out.add("HH"); else emit(out, "HH", "OW", "Y_GLIDE");
                i += 2; continue;
            }
            if (i == 0 && rem >= 2 && w.startsWith("wr", i)) { out.add("R"); i += 2; continue; }
            if (i == 0 && rem >= 2 && w.startsWith("kn", i)) { out.add("N"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("qu", i)) {
                if (isShortFollowingI(w, i + 2, n)) emit(out, "K", "UW");
                else if (i + 2 < n && w.charAt(i + 2) == 'o') { emit(out, "K", "OW"); i += 3; continue; }
                else emit(out, "K", "OW", "Y_GLIDE");
                i += 2; continue;
            }
            if (rem >= 2 && w.startsWith("sh", i)) { out.add("SH"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("ch", i)) { out.add("CH"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("th", i)) { out.add(i == 0 && VOICED_TH_WORDS.contains(w) ? "DH" : "TH"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("ng", i)) { out.add("NG"); if (isHardNgFollowedByG(w, i, n)) out.add("G"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("cc", i)) {
                if (i + 2 < n && isFrontEiy(w.charAt(i + 2))) emit(out, "K", "S"); else out.add("K");
                i += 2; continue;
            }

            if (rem >= 3 && w.startsWith("ear", i)) {
                if (i + 3 == n || isV(w.charAt(i + 3))) emit(out, "IY", "AA", "R"); else emit(out, "AA", "R");
                i += 3; continue;
            }
            if (rem >= 2 && w.startsWith("ea", i)) { out.add(i + 2 < n && w.charAt(i + 2) == 'd' && rem == 3 ? "EH" : "IY"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("ee", i)) { out.add("IY"); i += 2; continue; }
            if (rem >= 2 && (w.startsWith("ai", i) || w.startsWith("ay", i))) { out.add("EY"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("ey", i)) {
                out.add(i + 2 != n && i > 0 && w.charAt(i - 1) == 'k' ? "IY" : "EY");
                i += 2; continue;
            }
            if (rem >= 2 && (w.startsWith("oi", i) || w.startsWith("oy", i))) { out.add("OY"); i += 2; continue; }
            if (rem >= 2 && (w.startsWith("ou", i) || w.startsWith("ow", i))) {
                boolean isOwEnd = w.startsWith("ow", i) && i > 0 && rem == 2 && !isV(w.charAt(i - 1));
                out.add(isOwEnd ? "OW" : "AW");
                i += 2; continue;
            }
            if (rem >= 2 && w.startsWith("oo", i)) { out.add(i + 2 < n && w.charAt(i + 2) == 'k' ? "UH" : "UW"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("oa", i)) { out.add("OW"); i += 2; continue; }
            if (rem >= 2 && (w.startsWith("au", i) || w.startsWith("aw", i))) { out.add("AO_SHORT"); i += 2; continue; }
            if (rem >= 2 && w.startsWith("eu", i)) { out.add("YU"); i += 2; continue; }
            if (rem >= 2 && (w.startsWith("ue", i) || w.startsWith("ew", i))) {
                out.add(i > 0 && "ckmnfpbvdt".indexOf(w.charAt(i - 1)) >= 0 ? "YU" : "UW");
                i += 2; continue;
            }
            if (rem >= 2 && (w.startsWith("er", i) || w.startsWith("ir", i) || w.startsWith("ur", i) || w.startsWith("ar", i))
                    && (i + 2 == n || !isV(w.charAt(i + 2)))) {
                emit(out, "AA", "R"); i += 2; continue;
            }
            if (rem >= 2 && w.startsWith("or", i) && (i + 2 == n || !isV(w.charAt(i + 2)))) {
                emit(out, "OW", "R"); i += 2; continue;
            }

            char c = w.charAt(i);
            if (!isV(c) && rem >= 2 && w.charAt(i + 1) == c && "bdfgklmnprstz".indexOf(c) >= 0) { i++; rem--; }

            switch (c) {
                case 'a':
                    if (isLongVCe(w, i, n)) out.add("EY");
                    else if (i == n - 1) out.add("AA");
                    else if (i + 1 < n && w.charAt(i + 1) == 'l' && (i + 2 == n || !isV(w.charAt(i + 2)))) {
                        boolean shortAll = i + 2 < n && (w.charAt(i + 2) == 'l' || w.charAt(i + 2) == 'k' || w.charAt(i + 2) == 't');
                        out.add(shortAll ? "AO_SHORT" : "AA");
                    } else out.add("AE");
                    break;
                case 'e':
                    if (!((i == n - 1 && n >= 3 && !isEOnlyVowelWord(w)) || isSilentSuffixE(w, i, n) || isSilentPluralE(w, i, n))) {
                        out.add(i + 1 < n && isV(w.charAt(i + 1)) ? "IY" : "EH");
                    }
                    break;
                case 'i':
                    out.add((isLongVCe(w, i, n) || (i + 3 == n && (w.startsWith("nd", i + 1) || w.startsWith("gn", i + 1)))) ? "AY" : "IH");
                    break;
                case 'o':
                    out.add((isLongVCe(w, i, n) || i == n - 1) ? "OW" : "AO_SHORT");
                    break;
                case 'u':
                    if (isUhContext(w, i, n)) out.add("UH");
                    else if (i + 1 < n && isV(w.charAt(i + 1))) out.add("UW");
                    else if (isOpenSyllableU(w, i, n) || isLongVCe(w, i, n)) out.add(i > 0 && "slrj".indexOf(w.charAt(i - 1)) >= 0 ? "UW" : "YU");
                    else out.add("AH");
                    break;
                case 'y':
                    if (i == 0) out.add("Y_GLIDE");
                    else if (isLongVCe(w, i, n)) out.add("AY");
                    else out.add(i == n - 1 || !isV(w.charAt(i - 1)) ? "IY" : "Y_GLIDE");
                    break;
                case 'c': out.add(i + 1 < n && isFrontEiy(w.charAt(i + 1)) ? "S" : "K"); break;
                case 'g': out.add(i + 1 < n && isFrontEiy(w.charAt(i + 1)) && isRomanceSoftG(w, i) ? "JH" : "G"); break;
                case 'j': case 'z': out.add("JH"); break;
                case 'b': out.add("B"); break;
                case 'd': out.add("D"); break;
                case 'f': out.add("F"); break;
                case 'h': out.add("HH"); break;
                case 'k': case 'q': out.add("K"); break;
                case 'l': out.add("L"); break;
                case 'm': out.add("M"); break;
                case 'n': out.add("N"); break;
                case 'p': out.add("P"); break;
                case 'r': out.add("R"); break;
                case 's': out.add("S"); break;
                case 't': out.add("T"); break;
                case 'v': out.add("V"); break;
                case 'w': if (isShortFollowingI(w, i + 1, n)) out.add("UW"); else emit(out, "OW", "Y_GLIDE"); break;
                case 'x': if (i == 0) out.add("JH"); else emit(out, "K", "S"); break;
                default: break;
            }
            i++;
        }
        return out;
    }

    private static String phonemesToBangla(ArrayList<String> phones, String srcWord) {
        StringBuilder sb = new StringBuilder(phones.size() * 2 + 4);
        int m = phones.size();
        boolean prevCons = false, prevVowel = false;
        for (int idx = 0; idx < m; idx++) {
            String code = phones.get(idx);
            if (!VOWEL_PHONES.contains(code)) {
                String bnC = CONS_BN.get(code);
                if (bnC == null) continue;
                if ("NG".equals(code)) {
                    if (srcWord != null && srcWord.endsWith("ngy") && idx + 2 == m && VOWEL_PHONES.contains(phones.get(idx + 1))) {
                        sb.append("\u0982\u0997");
                        prevCons = true; prevVowel = false; continue;
                    }
                    sb.append("\u0982");
                    prevCons = false; prevVowel = false; continue;
                }
                if (prevCons && idx > 0 && shouldConjunct(phones.get(idx - 1), code, idx + 1 == m)) sb.append('\u09cd');
                sb.append(bnC);
                prevCons = true; prevVowel = false;
                continue;
            }
            if ("AO_SHORT".equals(code) || "SCHWA".equals(code)) {
                if (!prevCons) {
                    if (prevVowel) sb.append("\u09af\u09bc");
                    sb.append('\u0985');
                    prevVowel = true;
                } else {
                    prevVowel = false;
                }
                prevCons = false;
                continue;
            }
            if ("YU".equals(code)) { sb.append(prevCons ? "\u09bf\u0989" : "\u0987\u0989"); }
            else if ("OY".equals(code)) { sb.append(prevCons ? "\u09af\u09bc" : "\u0985\u09af\u09bc"); }
            else if ("AE".equals(code) || "AW".equals(code) || "AY".equals(code)) {
                if (prevCons) {
                    sb.append("AE".equals(code) ? "\u09cd\u09af\u09be" : ("AW".equals(code) ? "\u09be\u0989" : "\u09be\u0987"));
                } else {
                    if (prevVowel) sb.append("\u09af\u09bc");
                    sb.append("AE".equals(code) ? "\u0985\u09cd\u09af\u09be" : ("AW".equals(code) ? "\u0986\u0989" : "\u0986\u0987"));
                }
            } else if (prevCons) {
                String matra = MATRA_BN.get(code);
                if (matra != null) sb.append(matra);
            } else {
                boolean suppressUwGlide = prevVowel && ("IH".equals(code) || "IY".equals(code))
                        && idx > 0 && "UW".equals(phones.get(idx - 1));
                if (prevVowel && !suppressUwGlide) sb.append("\u09af\u09bc");
                String iv = INDEP_VOWEL_BN.get(code);
                sb.append(iv != null ? iv : "\u0985");
            }
            prevCons = false; prevVowel = true;
        }
        return sb.toString();
    }

    private static boolean shouldConjunct(String c1, String c2, boolean c2AtWordEnd) {
        if ("Y_GLIDE".equals(c1) || "Y_GLIDE".equals(c2)) return false;
        if (c2AtWordEnd && "S".equals(c2) && !"K".equals(c1)) return false;
        if (c2AtWordEnd && "D".equals(c2) && ("P".equals(c1) || "K".equals(c1) || "R".equals(c1))) return false;
        if ("R".equals(c2) && "PBTDKGVF".indexOf(c1.charAt(0)) >= 0) return true;
        if ("L".equals(c2) && "PBGKFVS".contains(c1)) return true;
        if ("R".equals(c1) && !"R".equals(c2) && !"HH".equals(c2)) return true;
        if ("S".equals(c1) && ("P".equals(c2) || "T".equals(c2) || "K".equals(c2) || "M".equals(c2) || "N".equals(c2) || "F".equals(c2))) return true;
        if ("M".equals(c1) && ("P".equals(c2) || "B".equals(c2) || "F".equals(c2))) return true;
        if ("N".equals(c1) && ("T".equals(c2) || "D".equals(c2) || "TH".equals(c2) || "DH".equals(c2)
                || "JH".equals(c2) || "CH".equals(c2) || "S".equals(c2) || "K".equals(c2) || "G".equals(c2))) return true;
        if ("K".equals(c1) && ("T".equals(c2) || "S".equals(c2))) return true;
        return "P".equals(c1) && "T".equals(c2) && !c2AtWordEnd;
    }

    private static boolean isShortFollowingI(String w, int iIdx, int n) {
        if (iIdx >= n || w.charAt(iIdx) != 'i' || isLongVCe(w, iIdx, n)) return false;
        if (iIdx + 2 < n && (w.startsWith("ld", iIdx + 1) || w.startsWith("re", iIdx + 1))) return false;
        return !(iIdx + 1 < n && isV(w.charAt(iIdx + 1)));
    }

    private static boolean isLongVCe(String w, int i, int n) {
        if (i + 2 >= n || isV(w.charAt(i + 1)) || w.charAt(i + 2) != 'e') return false;
        if (w.charAt(i) == 'i' && n >= 6) {
            char mid = w.charAt(i + 1);
            if ((mid == 'v' || mid == 'c') && (i + 3 == n || (i + 4 == n && w.charAt(i + 3) == 's'))) return false;
            if (mid == 't' && n >= 7 && i + 3 == n) return false;
        }
        return i + 3 == n
                || (i + 4 == n && (w.charAt(i + 3) == 's' || w.charAt(i + 3) == 'd' || w.charAt(i + 3) == 'r'))
                || (i + 5 == n && w.endsWith("ly"))
                || (i + 6 == n && w.endsWith("ful"))
                || (i + 7 == n && (w.endsWith("less") || w.endsWith("ment") || w.endsWith("ness")));
    }

    private static boolean isSilentPluralE(String w, int i, int n) {
        if (i < 2 || i + 2 != n || w.charAt(n - 1) != 's' || isV(w.charAt(i - 1))) return false;
        char prev = w.charAt(i - 1);
        if (prev == 's' || prev == 'x' || prev == 'z' || prev == 'c' || prev == 'g') return false;
        return !(prev == 'h' && (w.charAt(i - 2) == 's' || w.charAt(i - 2) == 'c'));
    }

    private static boolean isSilentSuffixE(String w, int i, int n) {
        if (i < 2 || i + 2 >= n || isV(w.charAt(i - 1))) return false;
        return (i + 3 == n && w.endsWith("ly")) || (i + 4 == n && w.endsWith("ful"))
                || (i + 5 == n && (w.endsWith("ment") || w.endsWith("ness") || w.endsWith("less")));
    }

    private static boolean isOpenSyllableU(String w, int i, int n) {
        return i + 2 < n && !isV(w.charAt(i + 1)) && isV(w.charAt(i + 2));
    }

    private static boolean isUhContext(String w, int i, int n) {
        if (i <= 0 || w.charAt(i - 1) != 'p') return false;
        return (i + 1 < n && w.charAt(i + 1) == 't')
                || (i + 2 < n && (w.startsWith("ll", i + 1) || w.startsWith("sh", i + 1)));
    }

    private static boolean isHardNgFollowedByG(String w, int i, int n) {
        if (i + 2 >= n) return false;
        char after = w.charAt(i + 2);
        if (after == 'r' || after == 'l') return true;
        if (i == 1) return w.startsWith("anger");
        if (i == 2) return startsWithAny(w, HARD_NG_I2);
        if (i == 3) return w.startsWith("younger") || w.startsWith("youngest") || w.startsWith("django");
        return i == 4 && (w.startsWith("stronger") || w.startsWith("strongest"));
    }

    private static boolean isRomanceSoftG(String w, int i) {
        if (i > 0 && w.charAt(i - 1) == 'g') return w.startsWith("suggest") || w.startsWith("exagger");
        if (i == 0 && startsWithAny(w, HARD_G_INIT)) return false;
        if (w.contains("burger") || startsWithAny(w, HARD_G_STEMS)) return false;
        return !(w.startsWith("gear", i) || w.startsWith("gift", i));
    }

    private static boolean startsWithAny(String w, String[] prefixes) {
        for (String p : prefixes) if (w.startsWith(p)) return true;
        return false;
    }

    private static boolean isEOnlyVowelWord(String w) {
        int n = w.length();
        for (int k = 0; k < n - 1; k++) if (isV(w.charAt(k))) return false;
        return n > 0 && w.charAt(n - 1) == 'e';
    }

    private static boolean isFrontEiy(char c) { return c == 'e' || c == 'i' || c == 'y'; }
    private static boolean isV(char c) { return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u'; }

    private static boolean isAsciiLower(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 'a' || c > 'z') return false;
        }
        return true;
    }

    private static boolean isBnConsonantChar(char c) {
        return (c >= '\u0995' && c <= '\u09b9') || (c >= '\u09dc' && c <= '\u09df') || c == '\u09bc';
    }
}
