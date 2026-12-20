package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLMData.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSentenceLang.*;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/** Rule-based English Grapheme-to-Phoneme (G2P) to Bangladeshi Bengali phonological converter. Handles arbitrary unseen English words as well as {@code <English stem> + <Bengali suffix>} hybrids. */
public final class GboardRamblerEnglishG2P {
    private static final String[] BN_ENCLITIC_SUFFIXES = {
        "gulote", "গুলোতে", "guloke", "গুলোকে", "gulor", "গুলোর", "gulo", "গুলো", "gula", "গুলা",
        "take", "টাকে", "tate", "টাতে", "tar", "টার", "tai", "টাই", "tao", "টাও", "ta", "টা", "ti", "টি", "ke", "কে", "te", "তে", "er", "ের", "ra", "রা", "r", "র", "e", "ে"
    };
    private static final String[] EN_DERIV_PREFIXES = {
        "under", "\u0986\u09a8\u09cd\u09a1\u09be\u09b0", "multi", "\u09ae\u09be\u09b2\u09cd\u099f\u09bf", "super", "\u09b8\u09c1\u09aa\u09be\u09b0", "inter", "\u0987\u09a8\u09cd\u099f\u09be\u09b0",
        "micro", "\u09ae\u09be\u0987\u0995\u09cd\u09b0\u09cb", "macro", "\u09ae\u09cd\u09af\u09be\u0995\u09cd\u09b0\u09cb", "ultra", "\u0986\u09b2\u09cd\u099f\u09cd\u09b0\u09be", "cyber", "\u09b8\u09be\u0987\u09ac\u09be\u09b0",
        "pseudo", "\u09b8\u09bf\u0989\u09a1\u09cb", "anti", "\u0985\u09cd\u09af\u09be\u09a8\u09cd\u099f\u09bf", "auto", "\u0985\u099f\u09cb", "over", "\u0993\u09ad\u09be\u09b0",
        "post", "\u09aa\u09cb\u09b8\u09cd\u099f", "meta", "\u09ae\u09c7\u099f\u09be", "semi", "\u09b8\u09c7\u09ae\u09bf", "tele", "\u099f\u09c7\u09b2\u09bf",
        "mini", "\u09ae\u09bf\u09a8\u09bf", "mega", "\u09ae\u09c7\u0997\u09be", "dis", "\u09a1\u09bf\u09b8", "mis", "\u09ae\u09bf\u09b8",
        "pre", "\u09aa\u09cd\u09b0\u09bf", "non", "\u09a8\u09a8", "sub", "\u09b8\u09be\u09ac", "un", "\u0986\u09a8", "re", "\u09b0\u09bf"
    };
    private static final String[] EN_DERIV_SUFFIXES = {"able", "ible", "ment", "ness", "less", "wise", "ware", "hood", "ship", "ally", "ful", "ous", "ive", "ity", "ist", "ize", "ise", "ly"};
    private static final String[] COMP_INFL_SUFFIXES = {"ings", "ing", "ed", "es", "s", "er", "ly"};
    private static final String[] EN_MORPH_SUFFIXES = {"tion", "tions", "sion", "sions", "cious", "tious", "ment", "ments", "ness", "izing", "ising", "ized", "ised"};
    private static final Set<String> BOUND_SUFFIX_NOT_WORD = Collections.unmodifiableSet(wordSet("ing ers est ish ism ist ize ise ous ive ary ory ity ion ment ness less able ible tion sion"));
    private static final Map<String, String> DERIV_SUF_BN = kvMap("able=\u09c7\u09ac\u09b2 ible=\u09bf\u09ac\u09b2 ment=\u09ae\u09c7\u09a8\u09cd\u099f ness=\u09a8\u09c7\u09b8 less=\u09b2\u09c7\u09b8 wise=\u0993\u09af\u09bc\u09be\u0987\u099c ware=\u0993\u09af\u09bc\u09cd\u09af\u09be\u09b0 hood=\u09b9\u09c1\u09a1 ship=\u09b6\u09bf\u09aa ally=\u09cd\u09af\u09be\u09b2\u09bf ful=\u09ab\u09c1\u09b2 ous=\u09be\u09b8 ive=\u09bf\u09ad ity=\u09bf\u099f\u09bf ist=\u09bf\u09b8\u09cd\u099f ize=\u09be\u0987\u099c ise=\u09be\u0987\u099c ly=\u09b2\u09bf");
    private static final Map<String, String> NON_CONS_SUF_FALLBACK = kvMap("\u09c7\u09ac\u09b2=\u098f\u09ac\u09b2 \u09bf\u09ac\u09b2=\u0987\u09ac\u09b2 \u09be\u09b8=\u09af\u09bc\u09be\u09b8 \u09bf\u09ad=\u0987\u09ad \u09bf\u099f\u09bf=\u0987\u099f\u09bf \u09bf\u09b8\u09cd\u099f=\u0987\u09b8\u09cd\u099f \u09be\u0987\u099c=\u0986\u0987\u099c");
    private static final Set<String> VOICED_TH_WORDS = wordSet("the this that they them then these those");
    private static final String[] HARD_NG_I2 = {"finger", "linger", "hunger", "longer", "longest", "monger", "mango", "tango", "bingo", "lingo", "mongo", "hungary"};
    private static final String[] HARD_G_INIT = {"get", "giv", "gir", "gif", "gea", "gig", "git", "gee", "gey", "gid", "gil", "gim", "giz"};
    private static final String[] HARD_G_STEMS = {"target", "retarget", "begin", "burger", "eager", "tiger", "forget", "unforget", "forgiv", "together", "altogether", "lager", "meager", "auger", "beget", "misgiv", "regift"};

    private static final byte P_B = 0, P_CH = 1, P_D = 2, P_DH = 3, P_F = 4, P_G = 5, P_HH = 6, P_JH = 7, P_K = 8, P_L = 9, P_M = 10, P_N = 11, P_P = 12, P_R = 13, P_S = 14, P_SH = 15, P_T = 16, P_TH = 17, P_V = 18, P_YG = 19, P_NG = 20, VB = 21,
            P_AA = 21, P_AE = 22, P_AH = 23, P_AOS = 24, P_AW = 25, P_AY = 26, P_EH = 27, P_EY = 28, P_IH = 29, P_IY = 30, P_OW = 31, P_OY = 32, P_SCHWA = 33, P_UH = 34, P_UW = 35, P_YU = 36;
    private static final String SIMPLE_C = "bdfhklmnpqrstv";
    private static final byte[] SIMPLE_P = {P_B, P_D, P_F, P_HH, P_K, P_L, P_M, P_N, P_P, P_K, P_R, P_S, P_T, P_V};
    private static final String[] CONS_BN = {"\u09ac", "\u099a", "\u09a1", "\u09a6", "\u09ab", "\u0997", "\u09b9", "\u099c", "\u0995", "\u09b2", "\u09ae", "\u09a8", "\u09aa", "\u09b0", "\u09b8", "\u09b6", "\u099f", "\u09a5", "\u09ad", "\u09af\u09bc", "\u0982"};
    private static final String[] MATRA_BN = {"\u09be", null, "\u09be", null, null, null, "\u09c7", "\u09c7", "\u09bf", "\u09bf", "\u09cb", null, null, "\u09c1", "\u09c1", null};
    private static final String[] INDEP_VOWEL_BN = {"\u0986", null, "\u0986", null, null, null, "\u098f", "\u098f", "\u0987", "\u0987", "\u0993", null, null, "\u0989", "\u0989", null};

    private GboardRamblerEnglishG2P() {}

    public static boolean isEnglishOrInflected(String lo, Set<String> en) { return isAsciiLower(lo) && ((en != null && en.contains(lo)) || findInflectedStem(lo, en) != null || isEnglishCompoundOrDerived(lo, en)); }
    public static boolean isEnglishCompoundOrDerived(String lo, Set<String> en) { return isAsciiLower(lo) && en != null && lo.length() >= 6 && !isAttestedBanglish(lo) && (findCompound(lo, en) != null || findCompInfl(lo, en) != null || findPref(lo, en) != null || findSuf(lo, en) != null); }

    public static boolean looksLikeEnglishMorphology(String lo) {
        if (!isAsciiLower(lo) || lo.length() < 6 || isAttestedBanglish(lo) || BN_DIGRAPH.matcher(lo).find()) return false;
        if (lo.length() >= 7 && (lo.endsWith("able") || lo.endsWith("ible"))) return true;
        for (String s : EN_MORPH_SUFFIXES) if (lo.endsWith(s)) return true;
        return false;
    }

    public static String transliterate(String lo, Set<String> en) {
        if (!isAsciiLower(lo)) return null;
        if (en == null || !en.contains(lo)) {
            String[] split = findInflectedStem(lo, en); String j = split == null ? null : joinEnclitic(resolveEnglishStem(split[0], en), split[1], split[2]);
            if (j != null) return j;
            if (en != null && !isAttestedBanglish(lo)) {
                String c; String[] comp = findCompound(lo, en); if (comp != null && (c = concatBn(resolveEnglishStem(comp[0], en), resolveEnglishStem(comp[1], en))) != null) return c;
                String[] ci = findCompInfl(lo, en), bc = ci != null ? findCompound(ci[0], en) : null; if (bc != null && (c = concatBn(resolveEnglishStem(bc[0], en), resolveEnglishStem(bc[1] + ci[1], en))) != null) return c;
                String[] pref = findPref(lo, en); if (pref != null && (c = concatBn(pref[0], resolveEnglishStem(pref[1], en))) != null) return c;
                String[] suf = findSuf(lo, en); if (suf != null && (c = concatBn(resolveEnglishStem(suf[0], en), DERIV_SUF_BN.get(suf[1]))) != null) return c;
            }
        }
        return runG2p(lo);
    }

    private static String joinEnclitic(String stemBn, String sufRom, String sufBn) {
        if (stemBn == null || stemBn.isEmpty()) return null;
        String joined = GboardRamblerPhoneticDecoder.joinSuffix(stemBn, sufRom, sufBn);
        return (joined == null && "e".equals(sufRom) && !isBnConsChar(stemBn.charAt(stemBn.length() - 1))) ? (stemBn + "\u09af\u09bc\u09c7") : joined;
    }

    private static String concatBn(String lBn, String rBn) {
        if (lBn == null || lBn.isEmpty() || rBn == null || rBn.isEmpty()) return null;
        char last = lBn.charAt(lBn.length() - 1); boolean endsCons = isBnConsChar(last);
        if ("\u09cd\u09af\u09be\u09b2\u09bf".equals(rBn) && (!endsCons || last == '\u09bc' || last == '\u09dc' || last == '\u09dd' || last == '\u09df')) return lBn + "\u0985\u09cd\u09af\u09be\u09b2\u09bf";
        if (!endsCons) { String fb = NON_CONS_SUF_FALLBACK.get(rBn); if (fb != null) return lBn + fb; }
        return lBn + rBn;
    }

    private static boolean isAttestedBanglish(String lo) {
        if (OVERRIDE.containsKey(lo) || CURATED_BANGLA_LOANS.containsKey(lo) || (!COLLISION_BANGLA.containsKey(lo) && loanTableDirect(lo) != null)) return false;
        return (!"rambler".equals(lo) && EXCEPTIONS.containsKey(lo)) || COLLISION_BANGLA.containsKey(lo) || BN_GRAM.contains(lo) || CONTEXT.contains(lo)
                || BN_CONTENT.contains(lo) || COLLISION.contains(lo) || DEMOTION_EXEMPT.contains(lo) || GboardRamblerTier1.get(lo) != null || banglish(lo) != null;
    }

    private static String[] findCompound(String lo, Set<String> en) {
        int n = lo.length(), bestSc = -1; String bestL = null, bestR = null; if (en == null || n < 7) return null;
        for (int i = 3; i <= n - 3; i++) {
            int l = i, r = n - i; if (Math.max(l, r) < 4) continue;
            String left = lo.substring(0, i), right = lo.substring(i); if (BOUND_SUFFIX_NOT_WORD.contains(right) || !en.contains(left) || !en.contains(right)) continue;
            int sc = Math.min(l, r) * 10 + (l >= 4 && r >= 4 ? 20 : 0); if (sc > bestSc) { bestSc = sc; bestL = left; bestR = right; }
        }
        return bestL != null ? new String[]{bestL, bestR} : null;
    }

    private static String[] findCompInfl(String lo, Set<String> en) {
        for (String suf : COMP_INFL_SUFFIXES) if (lo.length() - suf.length() >= 7 && lo.endsWith(suf)) { String base = lo.substring(0, lo.length() - suf.length()); if (findCompound(base, en) != null) return new String[]{base, suf}; }
        return null;
    }

    private static String[] findPref(String lo, Set<String> en) {
        for (int i = 0, n = lo.length(); i < EN_DERIV_PREFIXES.length; i += 2) { String pref = EN_DERIV_PREFIXES[i]; if (n - pref.length() >= 4 && lo.startsWith(pref)) { String stem = lo.substring(pref.length()); if (en.contains(stem)) return new String[]{EN_DERIV_PREFIXES[i + 1], stem}; } }
        return null;
    }

    private static String[] findSuf(String lo, Set<String> en) {
        for (String suf : EN_DERIV_SUFFIXES) if (lo.length() - suf.length() >= 4 && lo.endsWith(suf)) { String stem = lo.substring(0, lo.length() - suf.length()); if (en.contains(stem)) return new String[]{stem, suf}; if (en.contains(stem + "e")) return new String[]{stem + "e", suf}; }
        return null;
    }

    private static String[] findInflectedStem(String lo, Set<String> en) {
        if (EXCEPTIONS.containsKey(lo)) return null;
        if (en != null && !isAttestedBanglish(lo) && (findCompound(lo, en) != null || findCompInfl(lo, en) != null || findPref(lo, en) != null)) return null;
        String t1 = GboardRamblerTier1.get(lo), bn = banglish(lo), beam = null; boolean beamChecked = false;
        for (int i = 0, n = lo.length(); i < BN_ENCLITIC_SUFFIXES.length; i += 2) {
            String sr = BN_ENCLITIC_SUFFIXES[i], sb = BN_ENCLITIC_SUFFIXES[i + 1]; if (n - sr.length() < 4 || !lo.endsWith(sr)) continue;
            String stem = lo.substring(0, n - sr.length());
            boolean isEn = (en != null && en.contains(stem)) || CURATED_BANGLA_LOANS.containsKey(stem) || OVERRIDE.containsKey(stem) || (stem.length() >= 7 && isEnglishCompoundOrDerived(stem, en));
            if (!isEn) continue;
            if (!beamChecked) { beamChecked = true; beam = GboardRamblerPhoneticDecoder.decodeWordBeam(lo, null, null); }
            if (t1 != null || bn != null || beam != null) {
                String j = joinEnclitic(resolveEnglishStem(stem, en), sr, sb);
                if ((t1 != null && !t1.equals(j)) || (bn != null && !bn.equals(j)) || (beam != null && !beam.equals(j))) continue;
            }
            return new String[]{stem, sr, sb};
        }
        return null;
    }

    private static String resolveEnglishStem(String stem, Set<String> en) {
        String s = voice2(stem, stem); if (s != null || (s = CURATED_BANGLA_LOANS.get(stem)) != null || (s = OVERRIDE.get(stem)) != null) return s;
        if (en != null && !isAttestedBanglish(stem)) {
            String[] c = findCompound(stem, en); if (c != null && (s = concatBn(resolveEnglishStem(c[0], en), resolveEnglishStem(c[1], en))) != null) return s;
            String[] p = findPref(stem, en); if (p != null && (s = concatBn(p[0], resolveEnglishStem(p[1], en))) != null) return s;
        }
        return runG2p(stem);
    }

    private static String runG2p(String w) { byte[] out = new byte[w.length() * 2 + 4]; int m = englishToPhonemes(w, out); return m == 0 ? null : phonemesToBangla(out, m, w); }
    private static int em(byte[] o, int m, byte a, byte b) { o[m++] = a; o[m++] = b; return m; }
    private static int em(byte[] o, int m, byte a, byte b, byte c) { o[m++] = a; o[m++] = b; o[m++] = c; return m; }
    private static int em(byte[] o, int m, byte a, byte b, byte c, byte d) { o[m++] = a; o[m++] = b; o[m++] = c; o[m++] = d; return m; }

    private static int englishToPhonemes(String w, byte[] out) {
        int n = w.length(), i = 0, m = 0;
        while (i < n) {
            int rem = n - i;
            if (i > 0) {
                if (rem == 5 && w.endsWith("stion")) { m = em(out, m, P_S, P_CH, P_SCHWA, P_N); break; }
                if (rem == 5 && w.endsWith("ation")) { m = em(out, m, P_EY, P_SH, P_SCHWA, P_N); break; }
                if (rem == 4 && (w.endsWith("tion") || w.endsWith("sion"))) { m = em(out, m, P_SH, P_SCHWA, P_N); break; }
                if (rem == 4 && w.endsWith("ture")) { m = em(out, m, P_CH, P_AA, P_R); break; }
                if (rem == 4 && w.endsWith("sure")) { m = em(out, m, isV(w.charAt(i - 1)) ? P_JH : P_SH, P_AA, P_R); break; }
                if (rem == 4 && (w.endsWith("tial") || w.endsWith("cial"))) { m = em(out, m, P_SH, P_IY, P_AA, P_L); break; }
                if (rem == 4 && (w.endsWith("ious") || w.endsWith("eous"))) { m = em(out, m, P_IY, P_SCHWA, P_S); break; }
                if (rem == 4 && w.endsWith("ment")) { m = em(out, m, P_M, P_EH, P_N, P_T); break; }
                if (rem == 4 && w.endsWith("ness")) { m = em(out, m, P_N, P_EH, P_S); break; }
                if (rem == 4 && w.endsWith("less")) { m = em(out, m, P_L, P_EH, P_S); break; }
                if (rem == 3 && w.endsWith("ful")) { m = em(out, m, P_F, P_UH, P_L); break; }
                if (rem == 4 && (w.endsWith("able") || w.endsWith("ible"))) { m = em(out, m, w.charAt(i) == 'a' ? P_EY : P_IH, P_B, P_SCHWA, P_L); break; }
                if (rem == 3 && w.endsWith("que")) { out[m++] = P_K; break; }
                if (rem == 3 && w.endsWith("ing") && n >= 5) { m = em(out, m, P_IH, P_NG); break; }
                if (rem == 2 && w.endsWith("ed") && n >= 4 && !w.endsWith("bed") && !w.endsWith("shed") && !w.endsWith("fled") && !w.endsWith("sled") && !w.endsWith("shred") && !w.endsWith("bred")) {
                    char prev = w.charAt(i - 1); if (prev == 't' || prev == 'd') m = em(out, m, P_EH, P_D); else out[m++] = P_D; break;
                }
                if (rem == 3 && w.endsWith("ies") && n >= 4) { m = em(out, m, P_IY, P_JH); break; }
                if (rem == 2 && w.endsWith("ly") && n >= 4) { m = em(out, m, P_L, P_IY); break; }
                if (rem == 3 && w.endsWith("les") && !isV(w.charAt(i - 1)) && w.charAt(i - 1) != 'y' && n >= 5) { m = em(out, m, P_SCHWA, P_L, P_S); break; }
                if (rem == 2 && w.endsWith("le") && !isV(w.charAt(i - 1)) && w.charAt(i - 1) != 'y' && n >= 4) { m = em(out, m, P_SCHWA, P_L); break; }
                if (rem == 2 && w.endsWith("gn") && n >= 4) { out[m++] = P_N; break; }
            }
            if (rem >= 3 && w.startsWith("sch", i)) { if (i + 3 < n && w.charAt(i + 3) == 'e') out[m++] = P_SH; else m = em(out, m, P_S, P_K); i += 3; continue; }
            if (rem >= 3 && w.startsWith("tch", i)) { out[m++] = P_CH; i += 3; continue; }
            if (rem >= 3 && w.startsWith("dge", i)) { out[m++] = P_JH; i += (rem == 3 || (rem == 4 && w.charAt(i + 3) == 'd')) ? 3 : 2; continue; }
            if (rem >= 3 && w.startsWith("igh", i)) { out[m++] = P_AY; i += 3; continue; }
            if (rem >= 4 && (w.startsWith("ough", i) || w.startsWith("augh", i))) { out[m++] = P_AOS; i += 4; continue; }
            if (rem >= 2 && w.startsWith("ck", i)) { out[m++] = P_K; i += 2; continue; }
            if (rem >= 2 && w.startsWith("ph", i)) { out[m++] = P_F; i += 2; continue; }
            if (rem >= 2 && w.startsWith("gh", i)) { if (i == 0) out[m++] = P_G; i += 2; continue; }
            if (rem >= 2 && w.startsWith("wh", i)) { if (i + 2 < n && w.charAt(i + 2) == 'o') out[m++] = P_HH; else m = em(out, m, P_HH, P_OW, P_YG); i += 2; continue; }
            if (i == 0 && rem >= 2 && (w.startsWith("wr", i) || w.startsWith("kn", i))) { out[m++] = w.charAt(i) == 'w' ? P_R : P_N; i += 2; continue; }
            if (rem >= 2 && w.startsWith("qu", i)) {
                if (isShortFollowingI(w, i + 2, n)) m = em(out, m, P_K, P_UW);
                else if (i + 2 < n && w.charAt(i + 2) == 'o') { m = em(out, m, P_K, P_OW); i += 3; continue; }
                else m = em(out, m, P_K, P_OW, P_YG); i += 2; continue;
            }
            if (rem >= 2 && w.startsWith("sh", i)) { out[m++] = P_SH; i += 2; continue; }
            if (rem >= 2 && w.startsWith("ch", i)) { out[m++] = P_CH; i += 2; continue; }
            if (rem >= 2 && w.startsWith("th", i)) { out[m++] = (i == 0 && VOICED_TH_WORDS.contains(w)) ? P_DH : P_TH; i += 2; continue; }
            if (rem >= 2 && w.startsWith("ng", i)) { out[m++] = P_NG; if (isHardNgFollowedByG(w, i, n)) out[m++] = P_G; i += 2; continue; }
            if (rem >= 2 && w.startsWith("cc", i)) { if (i + 2 < n && isFrontEiy(w.charAt(i + 2))) m = em(out, m, P_K, P_S); else out[m++] = P_K; i += 2; continue; }
            if (rem >= 3 && w.startsWith("ear", i)) { if (i + 3 == n || isV(w.charAt(i + 3))) m = em(out, m, P_IY, P_AA, P_R); else m = em(out, m, P_AA, P_R); i += 3; continue; }
            if (rem >= 2 && w.startsWith("ea", i)) { out[m++] = (i + 2 < n && w.charAt(i + 2) == 'd' && rem == 3) ? P_EH : P_IY; i += 2; continue; }
            if (rem >= 2 && w.startsWith("ee", i)) { out[m++] = P_IY; i += 2; continue; }
            if (rem >= 2 && (w.startsWith("ai", i) || w.startsWith("ay", i))) { out[m++] = P_EY; i += 2; continue; }
            if (rem >= 2 && w.startsWith("ey", i)) { out[m++] = (i + 2 != n && i > 0 && w.charAt(i - 1) == 'k') ? P_IY : P_EY; i += 2; continue; }
            if (rem >= 2 && (w.startsWith("oi", i) || w.startsWith("oy", i))) { out[m++] = P_OY; i += 2; continue; }
            if (rem >= 2 && (w.startsWith("ou", i) || w.startsWith("ow", i))) { out[m++] = (w.startsWith("ow", i) && i > 0 && rem == 2 && !isV(w.charAt(i - 1))) ? P_OW : P_AW; i += 2; continue; }
            if (rem >= 2 && w.startsWith("oo", i)) { out[m++] = (i + 2 < n && w.charAt(i + 2) == 'k') ? P_UH : P_UW; i += 2; continue; }
            if (rem >= 2 && w.startsWith("oa", i)) { out[m++] = P_OW; i += 2; continue; }
            if (rem >= 2 && (w.startsWith("au", i) || w.startsWith("aw", i))) { out[m++] = P_AOS; i += 2; continue; }
            if (rem >= 2 && w.startsWith("eu", i)) { out[m++] = P_YU; i += 2; continue; }
            if (rem >= 2 && (w.startsWith("ue", i) || w.startsWith("ew", i))) { out[m++] = (i > 0 && "ckmnfpbvdt".indexOf(w.charAt(i - 1)) >= 0) ? P_YU : P_UW; i += 2; continue; }
            if (rem >= 2 && (w.startsWith("er", i) || w.startsWith("ir", i) || w.startsWith("ur", i) || w.startsWith("ar", i)) && (i + 2 == n || !isV(w.charAt(i + 2)))) { m = em(out, m, P_AA, P_R); i += 2; continue; }
            if (rem >= 2 && w.startsWith("or", i) && (i + 2 == n || !isV(w.charAt(i + 2)))) { m = em(out, m, P_OW, P_R); i += 2; continue; }

            char c = w.charAt(i); if (!isV(c) && rem >= 2 && w.charAt(i + 1) == c && "bdfgklmnprstz".indexOf(c) >= 0) i++;
            int simp = SIMPLE_C.indexOf(c);
            if (simp >= 0) out[m++] = SIMPLE_P[simp];
            else switch (c) {
                case 'a' -> {
                    if (isLongVCe(w, i, n)) out[m++] = P_EY; else if (i == n - 1) out[m++] = P_AA;
                    else if (i + 1 < n && w.charAt(i + 1) == 'l' && (i + 2 == n || !isV(w.charAt(i + 2)))) out[m++] = (i + 2 < n && (w.charAt(i + 2) == 'l' || w.charAt(i + 2) == 'k' || w.charAt(i + 2) == 't')) ? P_AOS : P_AA;
                    else out[m++] = P_AE;
                }
                case 'e' -> { if (!((i == n - 1 && n >= 3 && !isEOnlyVowelWord(w)) || isSilentSuffixE(w, i, n) || isSilentPluralE(w, i, n))) out[m++] = (i + 1 < n && isV(w.charAt(i + 1))) ? P_IY : P_EH; }
                case 'i' -> out[m++] = (isLongVCe(w, i, n) || (i + 3 == n && (w.startsWith("nd", i + 1) || w.startsWith("gn", i + 1)))) ? P_AY : P_IH;
                case 'o' -> out[m++] = (isLongVCe(w, i, n) || i == n - 1) ? P_OW : P_AOS;
                case 'u' -> { if (isUhContext(w, i, n)) out[m++] = P_UH; else if (i + 1 < n && isV(w.charAt(i + 1))) out[m++] = P_UW; else if (isOpenSyllableU(w, i, n) || isLongVCe(w, i, n)) out[m++] = (i > 0 && "slrj".indexOf(w.charAt(i - 1)) >= 0) ? P_UW : P_YU; else out[m++] = P_AH; }
                case 'y' -> { if (i == 0) out[m++] = P_YG; else if (isLongVCe(w, i, n)) out[m++] = P_AY; else out[m++] = (i == n - 1 || !isV(w.charAt(i - 1))) ? P_IY : P_YG; }
                case 'c' -> out[m++] = (i + 1 < n && isFrontEiy(w.charAt(i + 1))) ? P_S : P_K;
                case 'g' -> out[m++] = (i + 1 < n && isFrontEiy(w.charAt(i + 1)) && isRomanceSoftG(w, i)) ? P_JH : P_G;
                case 'j', 'z' -> out[m++] = P_JH;
                case 'w' -> { if (isShortFollowingI(w, i + 1, n)) out[m++] = P_UW; else m = em(out, m, P_OW, P_YG); }
                case 'x' -> { if (i == 0) out[m++] = P_JH; else m = em(out, m, P_K, P_S); }
                default -> {}
            }
            i++;
        }
        return m;
    }

    private static String phonemesToBangla(byte[] phones, int m, String srcWord) {
        StringBuilder sb = new StringBuilder(m * 2 + 4); boolean prevCons = false, prevVowel = false;
        for (int idx = 0; idx < m; idx++) {
            byte code = phones[idx];
            if (code < VB) {
                if (code == P_NG) {
                    if (srcWord != null && srcWord.endsWith("ngy") && idx + 2 == m && phones[idx + 1] >= VB) { sb.append("\u0982\u0997"); prevCons = true; prevVowel = false; continue; }
                    sb.append("\u0982"); prevCons = false; prevVowel = false; continue;
                }
                if (prevCons && idx > 0 && shouldConjunct(phones[idx - 1], code, idx + 1 == m)) sb.append('\u09cd');
                sb.append(CONS_BN[code]); prevCons = true; prevVowel = false; continue;
            }
            if (code == P_AOS || code == P_SCHWA) { if (!prevCons) { if (prevVowel) sb.append("\u09af\u09bc"); sb.append('\u0985'); prevVowel = true; } else prevVowel = false; prevCons = false; continue; }
            if (code == P_YU) sb.append(prevCons ? "\u09bf\u0989" : "\u0987\u0989");
            else if (code == P_OY) sb.append(prevCons ? "\u09af\u09bc" : "\u0985\u09af\u09bc");
            else if (code == P_AE || code == P_AW || code == P_AY) {
                if (prevCons) sb.append(code == P_AE ? "\u09cd\u09af\u09be" : (code == P_AW ? "\u09be\u0989" : "\u09be\u0987"));
                else { if (prevVowel) sb.append("\u09af\u09bc"); sb.append(code == P_AE ? "\u0985\u09cd\u09af\u09be" : (code == P_AW ? "\u0986\u0989" : "\u0986\u0987")); }
            } else if (prevCons) { String mat = MATRA_BN[code - VB]; if (mat != null) sb.append(mat); }
            else { if (prevVowel && !((code == P_IH || code == P_IY) && idx > 0 && phones[idx - 1] == P_UW)) sb.append("\u09af\u09bc"); String iv = INDEP_VOWEL_BN[code - VB]; sb.append(iv != null ? iv : "\u0985"); }
            prevCons = false; prevVowel = true;
        }
        return sb.toString();
    }

    private static boolean shouldConjunct(byte c1, byte c2, boolean c2End) {
        if (c1 == P_YG || c2 == P_YG || (c2End && c2 == P_S && c1 != P_K) || (c2End && c2 == P_D && (c1 == P_P || c1 == P_K || c1 == P_R))) return false;
        if (c2 == P_R && (c1 == P_P || c1 == P_B || c1 == P_T || c1 == P_TH || c1 == P_D || c1 == P_DH || c1 == P_K || c1 == P_G || c1 == P_V || c1 == P_F)) return true;
        if (c2 == P_L && (c1 == P_P || c1 == P_B || c1 == P_G || c1 == P_K || c1 == P_F || c1 == P_V || c1 == P_S)) return true;
        if ((c1 == P_R && c2 != P_R && c2 != P_HH) || (c1 == P_S && (c2 == P_P || c2 == P_T || c2 == P_K || c2 == P_M || c2 == P_N || c2 == P_F))) return true;
        if ((c1 == P_M && (c2 == P_P || c2 == P_B || c2 == P_F)) || (c1 == P_N && (c2 == P_T || c2 == P_D || c2 == P_TH || c2 == P_DH || c2 == P_JH || c2 == P_CH || c2 == P_S || c2 == P_K || c2 == P_G))) return true;
        return (c1 == P_K && (c2 == P_T || c2 == P_S)) || (c1 == P_P && c2 == P_T && !c2End);
    }

    private static boolean isShortFollowingI(String w, int iIdx, int n) { return iIdx < n && w.charAt(iIdx) == 'i' && !isLongVCe(w, iIdx, n) && !(iIdx + 2 < n && (w.startsWith("ld", iIdx + 1) || w.startsWith("re", iIdx + 1))) && !(iIdx + 1 < n && isV(w.charAt(iIdx + 1))); }

    private static boolean isLongVCe(String w, int i, int n) {
        if (i + 2 >= n || isV(w.charAt(i + 1)) || w.charAt(i + 2) != 'e') return false;
        if (w.charAt(i) == 'i' && n >= 6) {
            char mid = w.charAt(i + 1); if (((mid == 'v' || mid == 'c') && (i + 3 == n || (i + 4 == n && w.charAt(i + 3) == 's'))) || (mid == 't' && n >= 7 && i + 3 == n)) return false;
        }
        return i + 3 == n || (i + 4 == n && (w.charAt(i + 3) == 's' || w.charAt(i + 3) == 'd' || w.charAt(i + 3) == 'r')) || (i + 5 == n && w.endsWith("ly")) || (i + 6 == n && w.endsWith("ful")) || (i + 7 == n && (w.endsWith("less") || w.endsWith("ment") || w.endsWith("ness")));
    }

    private static boolean isSilentPluralE(String w, int i, int n) {
        if (i < 2 || i + 2 != n || w.charAt(n - 1) != 's' || isV(w.charAt(i - 1))) return false;
        char p = w.charAt(i - 1); return p != 's' && p != 'x' && p != 'z' && p != 'c' && p != 'g' && !(p == 'h' && (w.charAt(i - 2) == 's' || w.charAt(i - 2) == 'c'));
    }

    private static boolean isSilentSuffixE(String w, int i, int n) { return i >= 2 && i + 2 < n && !isV(w.charAt(i - 1)) && ((i + 3 == n && w.endsWith("ly")) || (i + 4 == n && w.endsWith("ful")) || (i + 5 == n && (w.endsWith("ment") || w.endsWith("ness") || w.endsWith("less")))); }
    private static boolean isOpenSyllableU(String w, int i, int n) { return i + 2 < n && !isV(w.charAt(i + 1)) && isV(w.charAt(i + 2)); }
    private static boolean isUhContext(String w, int i, int n) { return i > 0 && w.charAt(i - 1) == 'p' && ((i + 1 < n && w.charAt(i + 1) == 't') || (i + 2 < n && (w.startsWith("ll", i + 1) || w.startsWith("sh", i + 1)))); }

    private static boolean isHardNgFollowedByG(String w, int i, int n) {
        if (i + 2 >= n) return false; char after = w.charAt(i + 2); if (after == 'r' || after == 'l') return true;
        return switch (i) { case 1 -> w.startsWith("anger"); case 2 -> startsWithAny(w, HARD_NG_I2); case 3 -> w.startsWith("younger") || w.startsWith("youngest") || w.startsWith("django"); case 4 -> w.startsWith("stronger") || w.startsWith("strongest"); default -> false; };
    }

    private static boolean isRomanceSoftG(String w, int i) { return (i > 0 && w.charAt(i - 1) == 'g') ? (w.startsWith("suggest") || w.startsWith("exagger")) : !((i == 0 && startsWithAny(w, HARD_G_INIT)) || w.contains("burger") || startsWithAny(w, HARD_G_STEMS) || w.startsWith("gear", i) || w.startsWith("gift", i)); }
    private static boolean startsWithAny(String w, String[] prefixes) { for (String p : prefixes) if (w.startsWith(p)) return true; return false; }
    private static boolean isEOnlyVowelWord(String w) { int n = w.length(); for (int k = 0; k < n - 1; k++) if (isV(w.charAt(k))) return false; return n > 0 && w.charAt(n - 1) == 'e'; }
    private static boolean isFrontEiy(char c) { return c == 'e' || c == 'i' || c == 'y'; }
    private static boolean isV(char c) { return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u'; }
    private static boolean isAsciiLower(String s) { if (s == null || s.isEmpty()) return false; for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c < 'a' || c > 'z') return false; } return true; }
    private static boolean isBnConsChar(char c) { return isBnConsonant(c) || c == '\u09bc'; }
}
