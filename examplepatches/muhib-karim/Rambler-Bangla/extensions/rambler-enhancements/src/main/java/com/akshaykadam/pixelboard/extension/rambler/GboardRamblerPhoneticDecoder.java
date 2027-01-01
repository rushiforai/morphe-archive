package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLMData.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * Lexicon-guided weighted beam-search decoder converting Romanized Bengali ("Banglish")
 * into valid Bengali script using {@link GboardRamblerBanglaLexicon#hasPrefix(String)} pruning,
 * agglutinative suffix peeling, and context LM ranking.
 */
public final class GboardRamblerPhoneticDecoder {
    private static final int BEAM_WIDTH = 20, MAX_INPUT_LEN = 24;
    private static final String[] BANGLA_SUFFIXES = {
        "gulote", "গুলোতে", "guloke", "গুলোকে", "gulor", "গুলোর", "gulo", "গুলো", "gula", "গুলা",
        "derke", "দেরকে", "der", "দের", "take", "টাকে", "tate", "টাতে", "tar", "টার", "tai", "টাই", "tao", "টাও",
        "ta", "টা", "ti", "টি", "ke", "কে", "te", "তে", "er", "ের", "ra", "রা", "r", "র", "i", "ই", "o", "ও", "e", "ে"
    };

    private static final class BeamState implements Comparable<BeamState> {
        final String bn; final double cost; final boolean prevConsonant;
        BeamState(String bn, double cost, boolean prevConsonant) { this.bn = bn; this.cost = cost; this.prevConsonant = prevConsonant; }
        @Override public int compareTo(BeamState o) { return Double.compare(this.cost, o.cost); }
    }

    private GboardRamblerPhoneticDecoder() {}

    public static String decode(String romanLo, String prevBn, String nextBn) {
        if (!isAsciiAlpha(romanLo) || romanLo.length() < 2 || romanLo.length() > MAX_INPUT_LEN || GboardRamblerBanglaLexicon.ensureSnapshotNonBlocking() == null) return null;
        String direct = decodeWordBeam(romanLo, prevBn, nextBn);
        return direct != null ? direct : decodeAgglutinative(romanLo, prevBn, nextBn);
    }

    static boolean isStrictBanglaWord(String lo) {
        return isAsciiAlpha(lo) && lo.length() >= 2 && lo.length() <= MAX_INPUT_LEN && (GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo)
                || GboardRamblerTier1.get(lo) != null || GboardRamblerLoanSpell.banglish(lo) != null || decodeWordBeam(lo, null, null) != null);
    }

    private static ArrayList<BeamState>[] expandAllBeams(String lo) {
        int n = lo.length();
        @SuppressWarnings("unchecked") ArrayList<BeamState>[] beams = new ArrayList[n + 1];
        for (int i = 0; i <= n; i++) beams[i] = new ArrayList<>(BEAM_WIDTH * 2);
        beams[0].add(new BeamState("", 0.0, false));
        for (int pos = 0; pos < n; pos++) {
            ArrayList<BeamState> bucket = beams[pos]; if (bucket.isEmpty()) continue;
            bucket = pruneBucket(bucket, BEAM_WIDTH); beams[pos] = bucket;
            for (int b = 0; b < bucket.size(); b++) expand(lo, pos, n, bucket.get(b), beams);
        }
        return beams;
    }

    /** Returns up to {@code limit} distinct valid Bengali words ranked by LM context score minus beam cost. */
    public static List<String> decodeTopCandidates(String romanLo, String prevBn, int limit) {
        if (limit <= 0 || !isAsciiAlpha(romanLo) || romanLo.length() < 2 || romanLo.length() > MAX_INPUT_LEN
                || GboardRamblerBanglaLexicon.ensureSnapshotNonBlocking() == null) return Collections.emptyList();
        int n = romanLo.length();
        ArrayList<BeamState>[] beams = expandAllBeams(romanLo);
        ArrayList<BeamState> finals = beams[n];
        ArrayList<String> out = new ArrayList<>(limit);
        if (!finals.isEmpty()) {
            finals = pruneBucket(finals, 16);
            double maxAllowedCost = 2.2 + 0.18 * n;
            boolean lmReady = GboardRamblerBanglaLM.isLoaded();
            ArrayList<BeamState> scored = new ArrayList<>(finals.size());
            for (int i = 0; i < finals.size(); i++) {
                BeamState st = finals.get(i);
                if (st.cost > maxAllowedCost || !GboardRamblerBanglaLexicon.isValid(st.bn)) continue;
                double sc = lmReady ? GboardRamblerBanglaLM.contextScore(prevBn, st.bn, null) - (st.cost * 1.4) : -st.cost;
                scored.add(new BeamState(st.bn, -sc, st.prevConsonant));
            }
            Collections.sort(scored);
            HashSet<String> seen = new HashSet<>(limit * 2);
            for (int i = 0; i < scored.size() && out.size() < limit; i++) {
                String w = scored.get(i).bn;
                if (seen.add(w)) out.add(w);
            }
        }
        if (out.size() < limit) {
            String agg = decodeAgglutinative(romanLo, prevBn, null);
            if (agg != null && !agg.isEmpty() && !out.contains(agg)) out.add(agg);
        }
        return out;
    }

    /** Returns up to {@code limit} lowest-cost distinct lexicon-prefix Bengali stems for mid-word completions. */
    public static List<String> decodePrefixHypotheses(String romanLo, int limit) {
        if (limit <= 0 || !isAsciiAlpha(romanLo) || romanLo.length() < 2 || romanLo.length() > MAX_INPUT_LEN
                || GboardRamblerBanglaLexicon.ensureSnapshotNonBlocking() == null) return Collections.emptyList();
        ArrayList<BeamState>[] beams = expandAllBeams(romanLo);
        ArrayList<BeamState> finals = beams[romanLo.length()];
        if (finals.isEmpty()) return Collections.emptyList();
        finals = pruneBucket(finals, Math.max(limit * 3, 12));
        ArrayList<String> out = new ArrayList<>(limit);
        HashSet<String> seen = new HashSet<>(limit * 2);
        for (int i = 0; i < finals.size() && out.size() < limit; i++) {
            String stem = finals.get(i).bn;
            if (!stem.isEmpty() && seen.add(stem)) out.add(stem);
        }
        return out;
    }

    static String decodeWordBeam(String lo, String prevBn, String nextBn) {
        int n = lo.length();
        ArrayList<BeamState>[] beams = expandAllBeams(lo);
        ArrayList<BeamState> finals = beams[n]; if (finals.isEmpty()) return null;
        finals = pruneBucket(finals, 16);
        double maxAllowedCost = 2.2 + 0.18 * n, bestScore = Double.NEGATIVE_INFINITY; boolean lmReady = GboardRamblerBanglaLM.isLoaded(); String best = null;
        for (int i = 0; i < finals.size(); i++) {
            BeamState st = finals.get(i); if (st.cost > maxAllowedCost || !GboardRamblerBanglaLexicon.isValid(st.bn)) continue;
            double sc = lmReady ? GboardRamblerBanglaLM.contextScore(prevBn, st.bn, nextBn) - (st.cost * 1.4) : -st.cost;
            if (sc > bestScore) { bestScore = sc; best = st.bn; }
        }
        return best;
    }

    private static String decodeAgglutinative(String lo, String prevBn, String nextBn) {
        for (int i = 0, n = lo.length(); i < BANGLA_SUFFIXES.length; i += 2) {
            String sufRom = BANGLA_SUFFIXES[i]; if (n - sufRom.length() < 3 || !lo.endsWith(sufRom)) continue;
            String stemBn = resolveKnownStem(lo.substring(0, n - sufRom.length()), prevBn, nextBn);
            if (stemBn == null || stemBn.isEmpty()) continue;
            String joined = joinSuffix(stemBn, sufRom, BANGLA_SUFFIXES[i + 1]);
            if (joined != null) return joined;
        }
        return null;
    }

    private static String resolveKnownStem(String stem, String prevBn, String nextBn) {
        String s = GboardRamblerScriptFix.EXCEPTIONS.get(stem);
        if (s != null || (s = GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(stem)) != null || (s = GboardRamblerLoanSpell.OVERRIDE.get(stem)) != null
                || (s = GboardRamblerTier1.get(stem)) != null || (s = GboardRamblerLoanSpell.banglish(stem)) != null) return s;
        return decodeWordBeam(stem, prevBn, nextBn);
    }

    static String joinSuffix(String stemBn, String sufRom, String sufBn) {
        if (stemBn == null || stemBn.isEmpty()) return null;
        char last = stemBn.charAt(stemBn.length() - 1); if (last == '\u09cd') return null;
        boolean endsCons = isBnConsonant(last) || last == '\u09bc';
        if ("e".equals(sufRom) || "er".equals(sufRom)) {
            if (last == '\u0982') return stemBn + ("er".equals(sufRom) ? "\u09af\u09bc\u09c7\u09b0" : "\u09af\u09bc\u09c7");
            if (last == '\u09ce') return stemBn.substring(0, stemBn.length() - 1) + "\u09a4" + sufBn;
            return endsCons ? stemBn + sufBn : null;
        }
        if ("r".equals(sufRom)) return (endsCons || last == '\u09ce' || last == '\u0982') ? null : stemBn + sufBn;
        return (("i".equals(sufRom) || "o".equals(sufRom)) && stemBn.length() < 3) ? null : stemBn + sufBn;
    }

    private static ArrayList<BeamState> pruneBucket(ArrayList<BeamState> bucket, int limit) {
        Collections.sort(bucket); HashSet<String> seenT = new HashSet<>(limit * 2), seenF = new HashSet<>(limit * 2); ArrayList<BeamState> kept = new ArrayList<>(limit);
        for (int i = 0; i < bucket.size(); i++) { BeamState st = bucket.get(i); if ((st.prevConsonant ? seenT : seenF).add(st.bn)) { kept.add(st); if (kept.size() >= limit) break; } }
        return kept;
    }

    private static void expand(String lo, int pos, int n, BeamState st, List<BeamState>[] beams) {
        int rem = n - pos;
        if (rem >= 3) {
            switch ((lo.charAt(pos) << 16) | (lo.charAt(pos + 1) << 8) | lo.charAt(pos + 2)) {
                case ('k' << 16) | ('k' << 8) | 'h', ('k' << 16) | ('s' << 8) | 'h' -> pushConsonant(st, pos + 3, "\u0995\u09cd\u09b7", 0.05, beams);
                case ('c' << 16) | ('h' << 8) | 'h' -> { pushConsonant(st, pos + 3, "\u099b", 0.02, beams); pushConsonant(st, pos + 3, "\u099a", 0.35, beams); }
                case ('c' << 16) | ('c' << 8) | 'h' -> pushConsonant(st, pos + 3, "\u099a\u09cd\u099b", 0.04, beams);
                case ('s' << 16) | ('h' << 8) | 'w' -> pushConsonant(st, pos + 3, "\u09b6\u09cd\u09ac", 0.08, beams);
                case ('n' << 16) | ('n' << 8) | 'y' -> pushConsonant(st, pos + 3, "\u09a8\u09cd\u09af", 0.15, beams);
                case ('b' << 16) | ('h' << 8) | 'y' -> pushConsonant(st, pos + 3, "\u09ad\u09cd\u09af", 0.15, beams);
                case ('i' << 16) | ('y' << 8) | 'e' -> { pushVowel(st, pos + 3, "\u09bf\u09af\u09bc\u09c7", "\u0987\u09af\u09bc\u09c7", 0.04, beams); pushVowel(st, pos + 3, "\u09c0\u09af\u09bc\u09c7", "\u0988\u09af\u09bc\u09c7", 0.28, beams); }
                case ('a' << 16) | ('y' << 8) | 'e' -> pushVowel(st, pos + 3, "\u09be\u09af\u09bc\u09c7", "\u0986\u09af\u09bc\u09c7", 0.05, beams);
                case ('e' << 16) | ('y' << 8) | 'e' -> pushVowel(st, pos + 3, "\u09c7\u09af\u09bc\u09c7", "\u098f\u09af\u09bc\u09c7", 0.05, beams);
                case ('o' << 16) | ('y' << 8) | 'e' -> { pushState(st.bn + "\u09af\u09bc\u09c7", pos + 3, st.cost + 0.08, false, beams); pushState(st.bn + "\u0993\u09af\u09bc\u09c7", pos + 3, st.cost + 0.12, false, beams); }
                default -> {}
            }
        }
        if (rem >= 2) {
            switch ((lo.charAt(pos) << 8) | lo.charAt(pos + 1)) {
                case ('k' << 8) | 'h' -> pushConsonant(st, pos + 2, "\u0996", 0.02, beams);
                case ('g' << 8) | 'h' -> pushConsonant(st, pos + 2, "\u0998", 0.02, beams);
                case ('c' << 8) | 'h' -> { pushConsonant(st, pos + 2, "\u099a", 0.05, beams); pushConsonant(st, pos + 2, "\u099b", 0.14, beams); }
                case ('j' << 8) | 'h' -> pushConsonant(st, pos + 2, "\u099d", 0.02, beams);
                case ('t' << 8) | 'h' -> { pushConsonant(st, pos + 2, "\u09a5", 0.05, beams); pushConsonant(st, pos + 2, "\u09a0", 0.14, beams); }
                case ('d' << 8) | 'h' -> { pushConsonant(st, pos + 2, "\u09a7", 0.05, beams); pushConsonant(st, pos + 2, "\u09a2", 0.22, beams); }
                case ('p' << 8) | 'h' -> pushConsonant(st, pos + 2, "\u09ab", 0.02, beams);
                case ('b' << 8) | 'h' -> pushConsonant(st, pos + 2, "\u09ad", 0.02, beams);
                case ('s' << 8) | 'h' -> { pushConsonant(st, pos + 2, "\u09b6", 0.05, beams); pushConsonant(st, pos + 2, "\u09b7", 0.14, beams); pushConsonant(st, pos + 2, "\u09b8", 0.18, beams); }
                case ('r' << 8) | 'h' -> { pushConsonant(st, pos + 2, "\u09a2\u09bc", 0.05, beams); pushConsonant(st, pos + 2, "\u09a1\u09bc", 0.15, beams); }
                case ('n' << 8) | 'g' -> { pushState(st.bn + "\u0982", pos + 2, st.cost + 0.05, false, beams); pushConsonant(st, pos + 2, "\u0999", 0.22, beams); pushState(st.bn + "\u0999\u09cd\u0997", pos + 2, st.cost + 0.28, true, beams); }
                case ('n' << 8) | 'n' -> { pushConsonant(st, pos + 2, "\u09a8\u09cd\u09a8", 0.08, beams); pushConsonant(st, pos + 2, "\u09a8\u09cd\u09af", 0.22, beams); }
                case ('t' << 8) | 't' -> { pushConsonant(st, pos + 2, "\u09a4\u09cd\u09a4", 0.08, beams); pushConsonant(st, pos + 2, "\u09a4\u09cd\u09af", 0.26, beams); }
                case ('k' << 8) | 'k' -> pushConsonant(st, pos + 2, "\u0995\u09cd\u0995", 0.08, beams);
                case ('g' << 8) | 'g' -> pushConsonant(st, pos + 2, "\u0997\u09cd\u0997", 0.08, beams);
                case ('d' << 8) | 'd' -> { pushConsonant(st, pos + 2, "\u09a6\u09cd\u09a6", 0.08, beams); pushConsonant(st, pos + 2, "\u09a1\u09cd\u09a1", 0.14, beams); }
                case ('l' << 8) | 'l' -> pushConsonant(st, pos + 2, "\u09b2\u09cd\u09b2", 0.08, beams);
                case ('m' << 8) | 'm' -> pushConsonant(st, pos + 2, "\u09ae\u09cd\u09ae", 0.08, beams);
                case ('p' << 8) | 'p' -> pushConsonant(st, pos + 2, "\u09aa\u09cd\u09aa", 0.08, beams);
                case ('b' << 8) | 'b' -> pushConsonant(st, pos + 2, "\u09ac\u09cd\u09ac", 0.08, beams);
                case ('s' << 8) | 'w' -> { pushConsonant(st, pos + 2, "\u09b8\u09cd\u09ac", 0.08, beams); pushConsonant(st, pos + 2, "\u09b6\u09cd\u09ac", 0.14, beams); }
                case ('s' << 8) | 's' -> { pushConsonant(st, pos + 2, "\u09b8\u09cd\u09b8", 0.10, beams); pushConsonant(st, pos + 2, "\u09b6\u09cd\u09ac", 0.18, beams); }
                case ('e' << 8) | 'e' -> { pushVowel(st, pos + 2, "\u09c0", "\u0988", 0.04, beams); pushVowel(st, pos + 2, "\u09bf", "\u0987", 0.35, beams); }
                case ('o' << 8) | 'o' -> { pushVowel(st, pos + 2, "\u09c2", "\u098a", 0.04, beams); pushVowel(st, pos + 2, "\u09c1", "\u0989", 0.35, beams); }
                case ('o' << 8) | 'i' -> pushVowel(st, pos + 2, "\u09c8", "\u0990", 0.05, beams);
                case ('o' << 8) | 'u', ('o' << 8) | 'w' -> pushVowel(st, pos + 2, "\u09cc", "\u0994", 0.05, beams);
                case ('a' << 8) | 'i' -> { pushVowel(st, pos + 2, "\u09be\u0987", "\u0986\u0987", 0.04, beams); pushVowel(st, pos + 2, "\u09be\u09af\u09bc", "\u0986\u09af\u09bc", 0.12, beams); }
                case ('e' << 8) | 'i' -> { pushVowel(st, pos + 2, "\u09c7\u0987", "\u098f\u0987", 0.04, beams); pushVowel(st, pos + 2, "\u09c7\u09af\u09bc", "\u098f\u09af\u09bc", 0.14, beams); }
                case ('a' << 8) | 'o' -> pushVowel(st, pos + 2, "\u09be\u0993", "\u0986\u0993", 0.04, beams);
                case ('a' << 8) | 'u' -> pushVowel(st, pos + 2, "\u09be\u0989", "\u0986\u0989", 0.06, beams);
                case ('i' << 8) | 'e' -> pushVowel(st, pos + 2, "\u09bf\u09af\u09bc\u09c7", "\u0987\u09af\u09bc\u09c7", 0.06, beams);
                case ('a' << 8) | 'y' -> pushVowel(st, pos + 2, "\u09be\u09af\u09bc", "\u0986\u09af\u09bc", 0.06, beams);
                case ('r' << 8) | 'i' -> { if (st.prevConsonant) pushState(st.bn + "\u09c3", pos + 2, st.cost + 0.36, false, beams); }
                default -> {}
            }
        }
        switch (lo.charAt(pos)) {
            case 'a' -> { if (st.prevConsonant) { pushVowel(st, pos + 1, "\u09be", "\u0986", 0.0, beams); pushState(st.bn, pos + 1, st.cost + 0.65, false, beams); } else { pushVowel(st, pos + 1, "\u09be", "\u0986", 0.05, beams); pushVowel(st, pos + 1, "\u09be", "\u0985", 0.25, beams); } }
            case 'e' -> { if (st.prevConsonant) { pushVowel(st, pos + 1, "\u09c7", "\u098f", 0.0, beams); pushVowel(st, pos + 1, "\u09c8", "\u0990", 0.70, beams); } else { pushVowel(st, pos + 1, "\u09c7", "\u098f", 0.05, beams); if (!st.bn.isEmpty()) pushState(st.bn + "\u09af\u09bc\u09c7", pos + 1, st.cost + 0.30, false, beams); } }
            case 'i' -> { pushVowel(st, pos + 1, "\u09bf", "\u0987", st.prevConsonant ? 0.0 : 0.05, beams); pushVowel(st, pos + 1, "\u09c0", "\u0988", st.prevConsonant ? 0.35 : 0.45, beams); if (!st.prevConsonant && !st.bn.isEmpty()) pushState(st.bn + "\u09af\u09bc", pos + 1, st.cost + 0.38, true, beams); }
            case 'o' -> { if (st.prevConsonant) { pushState(st.bn, pos + 1, st.cost + 0.03, false, beams); pushVowel(st, pos + 1, "\u09cb", "\u0993", pos == n - 1 ? 0.04 : 0.14, beams); pushVowel(st, pos + 1, "\u09c1", "\u0989", 0.75, beams); } else { pushVowel(st, pos + 1, "\u09cb", "\u0985", 0.04, beams); pushVowel(st, pos + 1, "\u09cb", "\u0993", 0.18, beams); if (!st.bn.isEmpty()) pushState(st.bn + "\u0993", pos + 1, st.cost + 0.15, false, beams); } }
            case 'u' -> { pushVowel(st, pos + 1, "\u09c1", "\u0989", st.prevConsonant ? 0.0 : 0.05, beams); pushVowel(st, pos + 1, "\u09c2", "\u098a", st.prevConsonant ? 0.40 : 0.50, beams); }
            case 'k' -> { pushConsonant(st, pos + 1, "\u0995", 0.0, beams); pushConsonant(st, pos + 1, "\u0996", 0.55, beams); }
            case 'g' -> { pushConsonant(st, pos + 1, "\u0997", 0.0, beams); pushConsonant(st, pos + 1, "\u0998", 0.55, beams); }
            case 'c' -> { if (pos + 1 < n && "eiy".indexOf(lo.charAt(pos + 1)) >= 0) pushConsonant(st, pos + 1, "\u09b8", 0.08, beams); pushConsonant(st, pos + 1, "\u0995", 0.08, beams); }
            case 'j' -> { pushConsonant(st, pos + 1, "\u099c", 0.0, beams); pushConsonant(st, pos + 1, "\u09af", 0.28, beams); }
            case 'z' -> { pushConsonant(st, pos + 1, "\u099c", 0.0, beams); pushConsonant(st, pos + 1, "\u09af", 0.30, beams); }
            case 't' -> { pushConsonant(st, pos + 1, "\u09a4", 0.0, beams); pushConsonant(st, pos + 1, "\u099f", 0.14, beams); if (pos == n - 1 || "aeiou".indexOf(lo.charAt(pos + 1)) < 0) pushState(st.bn + "\u09ce", pos + 1, st.cost + 0.26, false, beams); pushConsonant(st, pos + 1, "\u09a5", 0.65, beams); }
            case 'd' -> { pushConsonant(st, pos + 1, "\u09a6", 0.0, beams); pushConsonant(st, pos + 1, "\u09a1", 0.14, beams); pushConsonant(st, pos + 1, "\u09a1\u09bc", 0.32, beams); pushConsonant(st, pos + 1, "\u09a7", 0.65, beams); }
            case 'n' -> { pushConsonant(st, pos + 1, "\u09a8", 0.0, beams); pushConsonant(st, pos + 1, "\u09a3", 0.22, beams); pushState(st.bn + "\u0982", pos + 1, st.cost + 0.48, false, beams); }
            case 'p' -> { pushConsonant(st, pos + 1, "\u09aa", 0.0, beams); pushConsonant(st, pos + 1, "\u09ab", 0.58, beams); }
            case 'f' -> pushConsonant(st, pos + 1, "\u09ab", 0.0, beams);
            case 'b' -> { pushConsonant(st, pos + 1, "\u09ac", 0.0, beams); pushConsonant(st, pos + 1, "\u09ad", 0.42, beams); }
            case 'v' -> { pushConsonant(st, pos + 1, "\u09ad", 0.0, beams); pushConsonant(st, pos + 1, "\u09ac", 0.45, beams); }
            case 'm' -> pushConsonant(st, pos + 1, "\u09ae", 0.0, beams);
            case 'y' -> { if (st.prevConsonant) { pushState(st.bn + "\u09cd\u09af", pos + 1, st.cost + 0.10, true, beams); pushConsonant(st, pos + 1, "\u09af\u09bc", 0.35, beams); } else { pushState(st.bn + "\u09af\u09bc", pos + 1, st.cost + 0.04, true, beams); if (st.bn.isEmpty()) pushState("\u0987", pos + 1, st.cost + 0.25, false, beams); } }
            case 'r' -> { pushConsonant(st, pos + 1, "\u09b0", 0.0, beams); pushConsonant(st, pos + 1, "\u09a1\u09bc", 0.16, beams); pushConsonant(st, pos + 1, "\u09a2\u09bc", 0.45, beams); }
            case 'l' -> pushConsonant(st, pos + 1, "\u09b2", 0.0, beams);
            case 's' -> { pushConsonant(st, pos + 1, "\u09b8", 0.0, beams); pushConsonant(st, pos + 1, "\u09b6", 0.30, beams); pushConsonant(st, pos + 1, "\u09b7", 0.42, beams); pushConsonant(st, pos + 1, "\u099b", 0.36, beams); }
            case 'h' -> { pushConsonant(st, pos + 1, "\u09b9", 0.0, beams); if (!st.bn.isEmpty()) pushState(st.bn + "\u0983", pos + 1, st.cost + 0.55, false, beams); }
            case 'w' -> { pushState(st.bn + (st.prevConsonant ? "\u09cd\u09ac" : "\u0993\u09af\u09bc"), pos + 1, st.cost + (st.prevConsonant ? 0.14 : 0.08), true, beams); if (pos > 0 && pos + 1 < n) pushConsonant(st, pos + 1, "\u09ac", 0.28, beams); }
            case 'q' -> pushConsonant(st, pos + 1, "\u0995", 0.05, beams);
            case 'x' -> pushState(st.bn + "\u0995\u09cd\u09b8", pos + 1, st.cost + 0.10, true, beams);
            default -> {}
        }
    }

    private static void pushVowel(BeamState st, int nextPos, String matra, String indep, double stepCost, List<BeamState>[] beams) {
        String base = st.bn + (st.prevConsonant ? matra : indep);
        pushState(base, nextPos, st.cost + stepCost, false, beams); pushState(base + "\u0981", nextPos, st.cost + stepCost + 0.32, false, beams);
    }

    private static void pushConsonant(BeamState st, int nextPos, String cons, double stepCost, List<BeamState>[] beams) {
        pushState(st.bn + cons, nextPos, st.cost + stepCost, true, beams);
        if (st.prevConsonant && !st.bn.isEmpty()) pushState(st.bn + "\u09cd" + cons, nextPos, st.cost + stepCost + 0.08, true, beams);
    }

    private static void pushState(String nextBn, int nextPos, double nextCost, boolean nextPrevCons, List<BeamState>[] beams) {
        if (!nextBn.isEmpty() && GboardRamblerBanglaLexicon.hasPrefix(nextBn)) beams[nextPos].add(new BeamState(nextBn, nextCost, nextPrevCons));
    }

    private static boolean isAsciiAlpha(String s) { if (s == null || s.isEmpty()) return false; for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c < 'a' || c > 'z') return false; } return true; }
}
