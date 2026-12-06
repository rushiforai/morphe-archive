package com.akshaykadam.pixelboard.extension.rambler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Lexicon-guided weighted beam-search decoder converting arbitrary Romanized Bengali ("Banglish")
 * into valid Bengali script using {@link GboardRamblerBanglaLexicon#hasPrefix(String)} pruning
 * across all 144,558 authoritative Bengali forms, plus agglutinative suffix peeling and context LM
 * ranking.
 */
public final class GboardRamblerPhoneticDecoder {
    private static final int BEAM_WIDTH = 20;
    private static final int MAX_INPUT_LEN = 24;

    private static final String[][] BANGLA_SUFFIXES = new String[][] {
            {"gulote", "গুলোতে"},
            {"guloke", "গুলোকে"},
            {"gulor", "গুলোর"},
            {"gulo", "গুলো"},
            {"gula", "গুলা"},
            {"derke", "দেরকে"},
            {"der", "দের"},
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
            {"i", "ই"},
            {"o", "ও"},
            {"e", "ে"}
    };

    private static final class BeamState implements Comparable<BeamState> {
        final String bn;
        final double cost;
        final boolean prevConsonant;

        BeamState(String bn, double cost, boolean prevConsonant) {
            this.bn = bn;
            this.cost = cost;
            this.prevConsonant = prevConsonant;
        }

        @Override
        public int compareTo(BeamState o) {
            return Double.compare(this.cost, o.cost);
        }
    }

    private GboardRamblerPhoneticDecoder() {
    }

    /**
     * Decodes a lowercase Romanized Banglish token in sentence context {@code (prevBn, nextBn)}.
     * Returns {@code null} if no lexicon-validated or stem-peeled Bengali match is confident.
     */
    public static String decode(String romanLo, String prevBn, String nextBn) {
        if (!isAsciiAlpha(romanLo) || romanLo.length() < 2 || romanLo.length() > MAX_INPUT_LEN) {
            return null;
        }
        if (GboardRamblerBanglaLexicon.ensureSnapshotNonBlocking() == null) {
            return null;
        }
        String direct = decodeWordBeam(romanLo, prevBn, nextBn);
        if (direct != null) {
            return direct;
        }
        return decodeAgglutinative(romanLo, prevBn, nextBn);
    }

    /** Returns true if {@code lo} directly decodes to a lexicon-validated Bengali word. */
    static boolean isStrictBanglaWord(String lo) {
        if (!isAsciiAlpha(lo) || lo.length() < 2 || lo.length() > MAX_INPUT_LEN) {
            return false;
        }
        if (GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo)
                || GboardRamblerTier1.get(lo) != null
                || GboardRamblerLoanSpell.banglish(lo) != null) {
            return true;
        }
        return decodeWordBeam(lo, null, null) != null;
    }

    static String decodeWordBeam(String lo, String prevBn, String nextBn) {
        int n = lo.length();
        @SuppressWarnings("unchecked")
        ArrayList<BeamState>[] beams = new ArrayList[n + 1];
        for (int i = 0; i <= n; i++) {
            beams[i] = new ArrayList<>(BEAM_WIDTH * 2);
        }
        beams[0].add(new BeamState("", 0.0, false));

        for (int pos = 0; pos < n; pos++) {
            ArrayList<BeamState> bucket = beams[pos];
            if (bucket.isEmpty()) {
                continue;
            }
            bucket = pruneBucket(bucket, BEAM_WIDTH);
            beams[pos] = bucket;

            for (int b = 0; b < bucket.size(); b++) {
                BeamState st = bucket.get(b);
                expand(lo, pos, n, st, beams);
            }
        }

        ArrayList<BeamState> finals = beams[n];
        if (finals.isEmpty()) {
            return null;
        }
        finals = pruneBucket(finals, 16);

        double maxAllowedCost = 2.2 + 0.18 * n;
        boolean lmReady = GboardRamblerBanglaLM.isLoaded();
        String best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < finals.size(); i++) {
            BeamState st = finals.get(i);
            if (st.cost > maxAllowedCost) {
                continue;
            }
            if (!GboardRamblerBanglaLexicon.isValid(st.bn)) {
                continue;
            }
            double score = lmReady
                    ? GboardRamblerBanglaLM.contextScore(prevBn, st.bn, nextBn) - (st.cost * 1.4)
                    : -st.cost;
            if (score > bestScore) {
                bestScore = score;
                best = st.bn;
            }
        }
        return best;
    }

    private static String decodeAgglutinative(String lo, String prevBn, String nextBn) {
        int n = lo.length();
        for (String[] pair : BANGLA_SUFFIXES) {
            String sufRom = pair[0];
            String sufBn = pair[1];
            int sufLen = sufRom.length();
            if (n - sufLen < 3 || !lo.endsWith(sufRom)) {
                continue;
            }
            String stem = lo.substring(0, n - sufLen);
            String stemBn = resolveKnownStem(stem, prevBn, nextBn);
            if (stemBn == null || stemBn.isEmpty()) {
                continue;
            }
            String joined = joinSuffix(stemBn, sufRom, sufBn);
            if (joined != null) {
                return joined;
            }
        }
        return null;
    }

    private static String resolveKnownStem(String stem, String prevBn, String nextBn) {
        String s = GboardRamblerScriptFix.EXCEPTIONS.get(stem);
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
        s = GboardRamblerTier1.get(stem);
        if (s != null) {
            return s;
        }
        s = GboardRamblerLoanSpell.banglish(stem);
        if (s != null) {
            return s;
        }
        return decodeWordBeam(stem, prevBn, nextBn);
    }

    static String joinSuffix(String stemBn, String sufRom, String sufBn) {
        if (stemBn == null || stemBn.isEmpty()) {
            return null;
        }
        char last = stemBn.charAt(stemBn.length() - 1);
        if (last == '\u09cd') {
            return null;
        }
        boolean endsConsonant = isBnConsonant(last);
        if ("e".equals(sufRom) || "er".equals(sufRom)) {
            if (last == '\u0982') {
                // মিটিং + er/e -> মিটিংয়ের / মিটিংয়ে (never illegal মিটিংের)
                return stemBn + ("er".equals(sufRom) ? "\u09af\u09bc\u09c7\u09b0" : "\u09af\u09bc\u09c7");
            }
            if (last == '\u09ce') {
                // বিদ্যুৎ + er/e -> বিদ্যুতের / বিদ্যুতে (never illegal বিদ্যুৎের)
                return stemBn.substring(0, stemBn.length() - 1) + "\u09a4" + sufBn;
            }
            if (!endsConsonant) {
                return null;
            }
            return stemBn + sufBn;
        }
        if ("r".equals(sufRom)) {
            if (endsConsonant || last == '\u09ce' || last == '\u0982') {
                return null;
            }
            return stemBn + sufBn;
        }
        if (("i".equals(sufRom) || "o".equals(sufRom)) && stemBn.length() < 3) {
            return null;
        }
        return stemBn + sufBn;
    }

    private static ArrayList<BeamState> pruneBucket(ArrayList<BeamState> bucket, int limit) {
        Collections.sort(bucket);
        HashMap<String, BeamState> dedup = new HashMap<>(limit * 2);
        ArrayList<BeamState> kept = new ArrayList<>(limit);
        for (int i = 0; i < bucket.size(); i++) {
            BeamState st = bucket.get(i);
            String key = st.bn + "|" + (st.prevConsonant ? "1" : "0");
            if (!dedup.containsKey(key)) {
                dedup.put(key, st);
                kept.add(st);
                if (kept.size() >= limit) {
                    break;
                }
            }
        }
        return kept;
    }

    private static void expand(String lo, int pos, int n, BeamState st, List<BeamState>[] beams) {
        int rem = n - pos;

        // Multi-char consonantal & glide clusters first
        if (rem >= 3) {
            String s3 = lo.substring(pos, pos + 3);
            if ("kkh".equals(s3) || "ksh".equals(s3)) {
                pushConsonant(st, pos + 3, "\u0995\u09cd\u09b7", 0.05, beams); // ক্ষ
            } else if ("chh".equals(s3)) {
                pushConsonant(st, pos + 3, "\u099b", 0.02, beams); // ছ
                pushConsonant(st, pos + 3, "\u099a", 0.35, beams); // চ
            } else if ("cch".equals(s3)) {
                pushConsonant(st, pos + 3, "\u099a\u09cd\u099b", 0.04, beams); // চ্ছ
            } else if ("shw".equals(s3)) {
                pushConsonant(st, pos + 3, "\u09b6\u09cd\u09ac", 0.08, beams); // শ্ব
            } else if ("nny".equals(s3)) {
                pushConsonant(st, pos + 3, "\u09a8\u09cd\u09af", 0.15, beams); // ন্য
            } else if ("bhy".equals(s3)) {
                pushConsonant(st, pos + 3, "\u09ad\u09cd\u09af", 0.15, beams); // ভ্য
            } else if ("iye".equals(s3)) {
                pushVowel(st, pos + 3, "\u09bf\u09af\u09bc\u09c7", "\u0987\u09af\u09bc\u09c7", 0.04, beams); // িয়ে
                pushVowel(st, pos + 3, "\u09c0\u09af\u09bc\u09c7", "\u0988\u09af\u09bc\u09c7", 0.28, beams); // ীয়ে
            } else if ("aye".equals(s3)) {
                pushVowel(st, pos + 3, "\u09be\u09af\u09bc\u09c7", "\u0986\u09af\u09bc\u09c7", 0.05, beams); // ায়ে
            } else if ("eye".equals(s3)) {
                pushVowel(st, pos + 3, "\u09c7\u09af\u09bc\u09c7", "\u098f\u09af\u09bc\u09c7", 0.05, beams); // েয়ে
            } else if ("oye".equals(s3)) {
                pushState(st.bn + "\u09af\u09bc\u09c7", pos + 3, st.cost + 0.08, false, beams); // য়ে (hoye -> হয়ে)
                pushState(st.bn + "\u0993\u09af\u09bc\u09c7", pos + 3, st.cost + 0.12, false, beams); // ওয়ে
            }
        }

        if (rem >= 2) {
            String s2 = lo.substring(pos, pos + 2);
            if ("kh".equals(s2)) {
                pushConsonant(st, pos + 2, "\u0996", 0.02, beams); // খ
            } else if ("gh".equals(s2)) {
                pushConsonant(st, pos + 2, "\u0998", 0.02, beams); // ঘ
            } else if ("ch".equals(s2)) {
                pushConsonant(st, pos + 2, "\u099a", 0.05, beams); // চ
                pushConsonant(st, pos + 2, "\u099b", 0.14, beams); // ছ
            } else if ("jh".equals(s2)) {
                pushConsonant(st, pos + 2, "\u099d", 0.02, beams); // ঝ
            } else if ("th".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09a5", 0.05, beams); // থ
                pushConsonant(st, pos + 2, "\u09a0", 0.14, beams); // ঠ
            } else if ("dh".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09a7", 0.05, beams); // ধ
                pushConsonant(st, pos + 2, "\u09a2", 0.22, beams); // ঢ
            } else if ("ph".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09ab", 0.02, beams); // ফ
            } else if ("bh".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09ad", 0.02, beams); // ভ
            } else if ("sh".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09b6", 0.05, beams); // শ
                pushConsonant(st, pos + 2, "\u09b7", 0.14, beams); // ষ
                pushConsonant(st, pos + 2, "\u09b8", 0.18, beams); // স
            } else if ("rh".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09a2\u09bc", 0.05, beams); // ঢ় (NFC)
                pushConsonant(st, pos + 2, "\u09a1\u09bc", 0.15, beams); // ড় (NFC)
            } else if ("ng".equals(s2)) {
                pushState(st.bn + "\u0982", pos + 2, st.cost + 0.05, false, beams); // ং
                pushConsonant(st, pos + 2, "\u0999", 0.22, beams); // ঙ
                pushState(st.bn + "\u0999\u09cd\u0997", pos + 2, st.cost + 0.28, true, beams); // ঙ্গ
            } else if ("nn".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09a8\u09cd\u09a8", 0.08, beams); // ন্ন
                pushConsonant(st, pos + 2, "\u09a8\u09cd\u09af", 0.22, beams); // ন্য (jonno -> জন্য)
            } else if ("tt".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09a4\u09cd\u09a4", 0.08, beams); // ত্ত
                pushConsonant(st, pos + 2, "\u09a4\u09cd\u09af", 0.26, beams); // ত্য (shotto -> সত্য)
            } else if ("kk".equals(s2)) {
                pushConsonant(st, pos + 2, "\u0995\u09cd\u0995", 0.08, beams); // ক্ক
            } else if ("gg".equals(s2)) {
                pushConsonant(st, pos + 2, "\u0997\u09cd\u0997", 0.08, beams); // গ্গ
            } else if ("dd".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09a6\u09cd\u09a6", 0.08, beams); // দ্দ
                pushConsonant(st, pos + 2, "\u09a1\u09cd\u09a1", 0.14, beams); // ড্ড
            } else if ("ll".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09b2\u09cd\u09b2", 0.08, beams); // ল্ল
            } else if ("mm".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09ae\u09cd\u09ae", 0.08, beams); // ম্ম
            } else if ("pp".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09aa\u09cd\u09aa", 0.08, beams); // প্প
            } else if ("bb".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09ac\u09cd\u09ac", 0.08, beams); // ব্ব
            } else if ("sw".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09b8\u09cd\u09ac", 0.08, beams); // স্ব
                pushConsonant(st, pos + 2, "\u09b6\u09cd\u09ac", 0.14, beams); // শ্ব
            } else if ("ss".equals(s2)) {
                pushConsonant(st, pos + 2, "\u09b8\u09cd\u09b8", 0.10, beams); // স্স
                pushConsonant(st, pos + 2, "\u09b6\u09cd\u09ac", 0.18, beams); // শ্ব
            } else if ("ee".equals(s2)) {
                pushVowel(st, pos + 2, "\u09c0", "\u0988", 0.04, beams);
                pushVowel(st, pos + 2, "\u09bf", "\u0987", 0.35, beams);
            } else if ("oo".equals(s2)) {
                pushVowel(st, pos + 2, "\u09c2", "\u098a", 0.04, beams);
                pushVowel(st, pos + 2, "\u09c1", "\u0989", 0.35, beams);
            } else if ("oi".equals(s2)) {
                pushVowel(st, pos + 2, "\u09c8", "\u0990", 0.05, beams);
            } else if ("ou".equals(s2) || "ow".equals(s2)) {
                pushVowel(st, pos + 2, "\u09cc", "\u0994", 0.05, beams);
            } else if ("ai".equals(s2)) {
                pushVowel(st, pos + 2, "\u09be\u0987", "\u0986\u0987", 0.04, beams); // াই / আই
                pushVowel(st, pos + 2, "\u09be\u09af\u09bc", "\u0986\u09af\u09bc", 0.12, beams); // ায় / আয়
            } else if ("ei".equals(s2)) {
                pushVowel(st, pos + 2, "\u09c7\u0987", "\u098f\u0987", 0.04, beams); // েই / এই
                pushVowel(st, pos + 2, "\u09c7\u09af\u09bc", "\u098f\u09af\u09bc", 0.14, beams); // েয়
            } else if ("ao".equals(s2)) {
                pushVowel(st, pos + 2, "\u09be\u0993", "\u0986\u0993", 0.04, beams); // াও / আও
            } else if ("au".equals(s2)) {
                pushVowel(st, pos + 2, "\u09be\u0989", "\u0986\u0989", 0.06, beams); // াউ / আউ
            } else if ("ie".equals(s2)) {
                pushVowel(st, pos + 2, "\u09bf\u09af\u09bc\u09c7", "\u0987\u09af\u09bc\u09c7", 0.06, beams); // িয়ে
            } else if ("ay".equals(s2)) {
                pushVowel(st, pos + 2, "\u09be\u09af\u09bc", "\u0986\u09af\u09bc", 0.06, beams); // ায় / আয়
            } else if ("ri".equals(s2) && st.prevConsonant) {
                pushState(st.bn + "\u09c3", pos + 2, st.cost + 0.36, false, beams); // ৃ (krishti -> কৃষ্টি, consumes both r+i)
            }
        }

        // Single-character rules
        char c = lo.charAt(pos);
        switch (c) {
            case 'a':
                if (st.prevConsonant) {
                    pushVowel(st, pos + 1, "\u09be", "\u0986", 0.0, beams); // া
                    pushState(st.bn, pos + 1, st.cost + 0.65, false, beams); // inherent অ written 'a'
                } else {
                    pushVowel(st, pos + 1, "\u09be", "\u0986", 0.05, beams); // আ
                    pushVowel(st, pos + 1, "\u09be", "\u0985", 0.25, beams); // অ
                }
                break;
            case 'e':
                if (st.prevConsonant) {
                    pushVowel(st, pos + 1, "\u09c7", "\u098f", 0.0, beams); // ে
                    pushVowel(st, pos + 1, "\u09c8", "\u0990", 0.70, beams); // ৈ
                } else {
                    pushVowel(st, pos + 1, "\u09c7", "\u098f", 0.05, beams); // এ
                    if (!st.bn.isEmpty()) {
                        pushState(st.bn + "\u09af\u09bc\u09c7", pos + 1, st.cost + 0.30, false, beams); // য়ে (NFC)
                    }
                }
                break;
            case 'i':
                if (st.prevConsonant) {
                    pushVowel(st, pos + 1, "\u09bf", "\u0987", 0.0, beams); // ি
                    pushVowel(st, pos + 1, "\u09c0", "\u0988", 0.35, beams); // ী
                } else {
                    pushVowel(st, pos + 1, "\u09bf", "\u0987", 0.05, beams); // ই
                    pushVowel(st, pos + 1, "\u09c0", "\u0988", 0.45, beams); // ঈ
                    if (!st.bn.isEmpty()) {
                        pushState(st.bn + "\u09af\u09bc", pos + 1, st.cost + 0.38, true, beams); // য় (NFC: baire->বাইরে)
                    }
                }
                break;
            case 'o':
                if (st.prevConsonant) {
                    pushState(st.bn, pos + 1, st.cost + 0.03, false, beams); // inherent অ
                    pushVowel(st, pos + 1, "\u09cb", "\u0993", pos == n - 1 ? 0.04 : 0.14, beams); // ো
                    pushVowel(st, pos + 1, "\u09c1", "\u0989", 0.75, beams); // ু
                } else {
                    pushVowel(st, pos + 1, "\u09cb", "\u0985", 0.04, beams); // অ
                    pushVowel(st, pos + 1, "\u09cb", "\u0993", 0.18, beams); // ও
                    if (!st.bn.isEmpty()) {
                        pushState(st.bn + "\u0993", pos + 1, st.cost + 0.15, false, beams); // ও
                    }
                }
                break;
            case 'u':
                if (st.prevConsonant) {
                    pushVowel(st, pos + 1, "\u09c1", "\u0989", 0.0, beams); // ু
                    pushVowel(st, pos + 1, "\u09c2", "\u098a", 0.40, beams); // ূ
                } else {
                    pushVowel(st, pos + 1, "\u09c1", "\u0989", 0.05, beams); // উ
                    pushVowel(st, pos + 1, "\u09c2", "\u098a", 0.50, beams); // ঊ
                }
                break;
            case 'k':
                pushConsonant(st, pos + 1, "\u0995", 0.0, beams);
                pushConsonant(st, pos + 1, "\u0996", 0.55, beams);
                break;
            case 'g':
                pushConsonant(st, pos + 1, "\u0997", 0.0, beams);
                pushConsonant(st, pos + 1, "\u0998", 0.55, beams);
                break;
            case 'c':
                if (pos + 1 < n) {
                    char nextC = lo.charAt(pos + 1);
                    if (nextC == 'e' || nextC == 'i' || nextC == 'y') {
                        pushConsonant(st, pos + 1, "\u09b8", 0.08, beams);
                    }
                }
                pushConsonant(st, pos + 1, "\u0995", 0.08, beams);
                break;
            case 'j':
                pushConsonant(st, pos + 1, "\u099c", 0.0, beams); // জ
                pushConsonant(st, pos + 1, "\u09af", 0.28, beams); // য
                break;
            case 'z':
                pushConsonant(st, pos + 1, "\u099c", 0.0, beams);
                pushConsonant(st, pos + 1, "\u09af", 0.30, beams);
                break;
            case 't':
                pushConsonant(st, pos + 1, "\u09a4", 0.0, beams); // ত
                pushConsonant(st, pos + 1, "\u099f", 0.14, beams); // ট
                if (pos == n - 1 || !isAsciiVowel(lo.charAt(pos + 1))) {
                    pushState(st.bn + "\u09ce", pos + 1, st.cost + 0.26, false, beams); // ৎ
                }
                pushConsonant(st, pos + 1, "\u09a5", 0.65, beams);
                break;
            case 'd':
                pushConsonant(st, pos + 1, "\u09a6", 0.0, beams); // দ
                pushConsonant(st, pos + 1, "\u09a1", 0.14, beams); // ড
                pushConsonant(st, pos + 1, "\u09a1\u09bc", 0.32, beams); // ড় (NFC)
                pushConsonant(st, pos + 1, "\u09a7", 0.65, beams);
                break;
            case 'n':
                pushConsonant(st, pos + 1, "\u09a8", 0.0, beams); // ন
                pushConsonant(st, pos + 1, "\u09a3", 0.22, beams); // ণ
                pushState(st.bn + "\u0982", pos + 1, st.cost + 0.48, false, beams); // ং
                break;
            case 'p':
                pushConsonant(st, pos + 1, "\u09aa", 0.0, beams);
                pushConsonant(st, pos + 1, "\u09ab", 0.58, beams);
                break;
            case 'f':
                pushConsonant(st, pos + 1, "\u09ab", 0.0, beams);
                break;
            case 'b':
                pushConsonant(st, pos + 1, "\u09ac", 0.0, beams);
                pushConsonant(st, pos + 1, "\u09ad", 0.42, beams);
                break;
            case 'v':
                pushConsonant(st, pos + 1, "\u09ad", 0.0, beams);
                pushConsonant(st, pos + 1, "\u09ac", 0.45, beams);
                break;
            case 'm':
                pushConsonant(st, pos + 1, "\u09ae", 0.0, beams);
                break;
            case 'y':
                if (st.prevConsonant) {
                    pushState(st.bn + "\u09cd\u09af", pos + 1, st.cost + 0.10, true, beams); // ্য jofola
                    pushConsonant(st, pos + 1, "\u09af\u09bc", 0.35, beams); // য় (NFC)
                } else {
                    pushState(st.bn + "\u09af\u09bc", pos + 1, st.cost + 0.04, true, beams); // য় (NFC)
                    if (st.bn.isEmpty()) {
                        pushState("\u0987", pos + 1, st.cost + 0.25, false, beams);
                    }
                }
                break;
            case 'r':
                pushConsonant(st, pos + 1, "\u09b0", 0.0, beams); // র
                pushConsonant(st, pos + 1, "\u09a1\u09bc", 0.16, beams); // ড় (NFC)
                pushConsonant(st, pos + 1, "\u09a2\u09bc", 0.45, beams); // ঢ় (NFC)
                break;
            case 'l':
                pushConsonant(st, pos + 1, "\u09b2", 0.0, beams);
                break;
            case 's':
                pushConsonant(st, pos + 1, "\u09b8", 0.0, beams); // স
                pushConsonant(st, pos + 1, "\u09b6", 0.30, beams); // শ
                pushConsonant(st, pos + 1, "\u09b7", 0.42, beams); // ষ
                pushConsonant(st, pos + 1, "\u099b", 0.36, beams); // ছ (colloquial korse/bujhsi)
                break;
            case 'h':
                pushConsonant(st, pos + 1, "\u09b9", 0.0, beams);
                if (!st.bn.isEmpty()) {
                    pushState(st.bn + "\u0983", pos + 1, st.cost + 0.55, false, beams); // ঃ
                }
                break;
            case 'w':
                if (st.prevConsonant) {
                    pushState(st.bn + "\u09cd\u09ac", pos + 1, st.cost + 0.14, true, beams); // ্ব ba-phola
                } else {
                    pushState(st.bn + "\u0993\u09af\u09bc", pos + 1, st.cost + 0.08, true, beams); // ওয় (NFC)
                }
                if (pos > 0 && pos + 1 < n) {
                    pushConsonant(st, pos + 1, "\u09ac", 0.28, beams);
                }
                break;
            case 'q':
                pushConsonant(st, pos + 1, "\u0995", 0.05, beams);
                break;
            case 'x':
                pushState(st.bn + "\u0995\u09cd\u09b8", pos + 1, st.cost + 0.10, true, beams);
                break;
            default:
                break;
        }
    }

    private static void pushVowel(
            BeamState st,
            int nextPos,
            String matra,
            String indepVowel,
            double stepCost,
            List<BeamState>[] beams) {
        String base = st.prevConsonant ? st.bn + matra : st.bn + indepVowel;
        pushState(base, nextPos, st.cost + stepCost, false, beams);
        // Optional nasal chandrabindu (e.g. চাঁদ, পাঁচ, বাঁশ)
        pushState(base + "\u0981", nextPos, st.cost + stepCost + 0.32, false, beams);
    }

    private static void pushConsonant(
            BeamState st,
            int nextPos,
            String cons,
            double stepCost,
            List<BeamState>[] beams) {
        pushState(st.bn + cons, nextPos, st.cost + stepCost, true, beams);
        if (st.prevConsonant && !st.bn.isEmpty()) {
            pushState(st.bn + "\u09cd" + cons, nextPos, st.cost + stepCost + 0.08, true, beams);
        }
    }

    private static void pushState(
            String nextBn,
            int nextPos,
            double nextCost,
            boolean nextPrevConsonant,
            List<BeamState>[] beams) {
        if (nextBn.isEmpty() || !GboardRamblerBanglaLexicon.hasPrefix(nextBn)) {
            return;
        }
        beams[nextPos].add(new BeamState(nextBn, nextCost, nextPrevConsonant));
    }

    private static boolean isAsciiAlpha(String s) {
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

    private static boolean isAsciiVowel(char c) {
        return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u';
    }

    private static boolean isBnConsonant(char c) {
        return (c >= '\u0995' && c <= '\u09b9') || (c >= '\u09dc' && c <= '\u09df') || c == '\u09bc';
    }
}
