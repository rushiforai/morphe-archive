// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Common Japanese readings, rare readings, conjugations, katakana, names, counters, brands,
 * phrases, and function words. Ported from Meltype's CommonReadings & JapaneseLexicon.
 */
public final class JapaneseLexicon {
    private static final double FUNCTION_WORD_COST = 0.8;
    private static final double WORD_COST_PER_WORD = 1.0;
    private static final double SINGLE_KANA_WORD_COST = 1.5;

    private static final Set<String> FUNCTION_WORDS = new HashSet<>(Arrays.asList(
        "は", "が", "を", "に", "で", "と", "も", "へ", "の", "や", "か", "ね", "よ", "な", "わ", "さ", "ぞ", "ぜ",
        "だ", "です", "でし", "でしょ", "ます", "まし", "ませ", "ましょ", "た", "て", "だっ", "ない", "なかっ", "なく", "なけれ",
        "たい", "たく", "たかっ", "れる", "れ", "られ", "られる", "せる", "せ", "させ", "させる", "ば", "う", "よう", "ん",
        "し", "する", "さ", "しろ", "すれ", "して", "した", "しない", "こと", "もの", "ので", "から", "まで", "より", "けど", "けれど",
        "ながら", "って", "という", "では", "でも", "ください", "くださ", "ちゃ", "じゃ", "じゃない", "ちゃう", "いる", "い", "いた", "いて",
        "ある", "あり", "あっ", "おり", "おる", "ござい", "ございます", "だけ", "しか", "ほど", "くらい", "ぐらい", "など", "なら",
        "たら", "だら", "たり", "だり", "ずつ", "そう", "らしい", "みたい", "ほう", "とき", "ところ", "ため", "はず", "わけ",
        "ました", "ません", "ましょう", "ませんでした", "でした", "でしょう", "ている", "ていた", "てい", "てる", "てた", "ちゃった", "なかった", "たかった",
        "ないで", "なくて", "られた", "れた", "でしょうか", "ですか", "ますか", "ですね", "ますね", "ですよ", "ますよ"
    ));

    private static final Set<String> INFLECTION_AUXILIARIES = new HashSet<>(Arrays.asList(
        "う", "た", "て", "ば", "れ", "ん", "てる", "てた", "ている", "てい", "ていた", "ちゃう", "ちゃった"
    ));

    private static final Map<Character, String> GODAN_ROWS = new HashMap<>();
    static {
        GODAN_ROWS.put('う', "わいえお");
        GODAN_ROWS.put('く', "かきけこ");
        GODAN_ROWS.put('ぐ', "がぎげご");
        GODAN_ROWS.put('す', "さしせそ");
        GODAN_ROWS.put('つ', "たちてと");
        GODAN_ROWS.put('ぬ', "なにねの");
        GODAN_ROWS.put('ぶ', "ばびべぼ");
        GODAN_ROWS.put('む', "まみめも");
        GODAN_ROWS.put('る', "らりれろ");
    }

    private static final String O_ROW = "おこそとのほもよろをごぞどぼぽょぉ";
    private static final String U_ROW = "うくすつぬふむゆるぐずづぶぷゅぅ";

    private static final class Conjugation {
        final PackedWordSet forms;
        final PackedWordSet otherForms;
        final PackedWordSet inflecting;
        final PackedWordSet irrealis;

        Conjugation(PackedWordSet forms, PackedWordSet otherForms, PackedWordSet inflecting, PackedWordSet irrealis) {
            this.forms = forms;
            this.otherForms = otherForms;
            this.inflecting = inflecting;
            this.irrealis = irrealis;
        }

        boolean isInflected(String kana) {
            return forms.contains(kana) || otherForms.contains(kana);
        }
    }

    public final PackedWordSet commonWords;
    public final PackedWordSet ichidanStems;
    public final PackedWordSet katakana;
    public final PackedWordSet names;
    public final PackedWordSet counters;
    public final PackedWordSet brands;
    public final PackedWordSet phrases;
    public final PackedWordSet rare;
    private final Conjugation commonConj;
    private final Conjugation rareConj;
    private final int maxCommonLength;

    public JapaneseLexicon(DictionaryLoader loader) {
        String commonText = loader.read("readings.txt") + "\n" + loader.read("readings-extra.txt");
        this.commonWords = PackedWordSet.fromLines(commonText, true);

        List<String> ichidan = new ArrayList<>();
        for (String line : DictionaryLoader.dataLines(commonText)) {
            int tab = line.indexOf('\t');
            if (tab < 0) continue;
            String reading = line.substring(0, tab);
            if (reading.length() >= 2 && reading.charAt(reading.length() - 1) == 'る') {
                String kinds = line.substring(tab + 1);
                for (String k : kinds.split(",")) {
                    if ("v1".equals(k)) {
                        ichidan.add(reading.substring(0, reading.length() - 1));
                        break;
                    }
                }
            }
        }
        this.ichidanStems = PackedWordSet.fromWords(ichidan);
        this.katakana = PackedWordSet.fromLines(loader.read("katakana.txt"));

        List<String> nameList = new ArrayList<>();
        for (String line : DictionaryLoader.dataLines(loader.read("names.txt"))) {
            nameList.add(withoutLongVowels(line));
        }
        this.names = PackedWordSet.fromWords(nameList);
        this.counters = PackedWordSet.fromLines(loader.read("counters.txt"));

        List<String> brandReadings = new ArrayList<>();
        for (String line : DictionaryLoader.dataLines(loader.read("brands.txt"))) {
            int sp = line.indexOf(' ');
            brandReadings.add(sp >= 0 ? line.substring(0, sp) : line);
        }
        this.brands = PackedWordSet.fromWords(brandReadings);

        List<String> phraseReadings = new ArrayList<>();
        for (String line : DictionaryLoader.dataLines(loader.read("phrases.txt"))) {
            int tab = line.indexOf('\t');
            phraseReadings.add(tab >= 0 ? line.substring(0, tab) : line);
        }
        this.phrases = PackedWordSet.fromWords(phraseReadings);

        String rareText = loader.read("readings-rare.txt");
        this.rare = PackedWordSet.fromLines(rareText, true);

        this.commonConj = parseConjugations(commonText, this.commonWords, 1, FUNCTION_WORDS);
        this.rareConj = parseConjugations(rareText, this.rare, 3, null);
        this.maxCommonLength = Math.max(commonWords.maxLength(), commonConj.forms.maxLength());
    }

    private static Conjugation parseConjugations(
        String readingsText,
        PackedWordSet baseWords,
        int minFormLen,
        Set<String> extraForms
    ) {
        List<String> rawForms = new ArrayList<>();
        List<String> inflecting = new ArrayList<>();
        List<String> irrealis = new ArrayList<>();
        for (String line : DictionaryLoader.dataLines(readingsText)) {
            int tab = line.indexOf('\t');
            if (tab < 0) continue;
            String word = line.substring(0, tab);
            String kindsStr = line.substring(tab + 1);
            inflecting.add(word);
            for (String kind : kindsStr.split(",")) {
                addConjugations(word, kind, rawForms);
                addIrrealisForms(word, kind, irrealis);
            }
        }
        List<String> forms = new ArrayList<>();
        List<String> otherForms = new ArrayList<>();
        if (extraForms != null) {
            for (String f : extraForms) {
                if (f.length() >= minFormLen && !baseWords.contains(f)) forms.add(f);
            }
        }
        for (String f : rawForms) {
            if (f.length() >= minFormLen && !baseWords.contains(f)) forms.add(f);
            else otherForms.add(f);
        }
        return new Conjugation(
            PackedWordSet.fromWords(forms),
            PackedWordSet.fromWords(otherForms),
            PackedWordSet.fromWords(inflecting),
            PackedWordSet.fromWords(irrealis)
        );
    }

    private static void addIrrealisForms(String word, String kind, List<String> out) {
        if (word.length() < 2) return;
        if ("v1".equals(kind) && word.charAt(word.length() - 1) == 'る') {
            out.add(word.substring(0, word.length() - 1));
        } else if ("vk".equals(kind) && word.endsWith("くる")) {
            out.add(word.substring(0, word.length() - 2) + "こ");
        } else if ("vs".equals(kind) && word.endsWith("する")) {
            String stem = word.substring(0, word.length() - 2);
            out.add(stem + "さ");
            out.add(stem + "せ");
        } else if (kind.startsWith("v5")) {
            String row = GODAN_ROWS.get(word.charAt(word.length() - 1));
            if (row != null) out.add(word.substring(0, word.length() - 1) + row.charAt(0));
        }
    }

    private static void addConjugations(String word, String kind, List<String> forms) {
        if (word.length() < 2) return;
        String stem = word.substring(0, word.length() - 1);
        char last = word.charAt(word.length() - 1);
        if ("v1".equals(kind)) {
            if (last != 'る') return;
            for (String e : new String[] {"", "て", "た", "てる", "ちゃ", "ちゃっ", "ろ", "れ"}) {
                forms.add(stem + e);
            }
        } else if ("i".equals(kind)) {
            if (last != 'い') return;
            for (String e : new String[] {"く", "かっ", "けれ", "さ", "そう"}) forms.add(stem + e);
            if ("いい".equals(word)) {
                forms.add("よく");
                forms.add("よかっ");
                forms.add("よけれ");
            }
        } else if ("vk".equals(kind)) {
            if (word.endsWith("くる")) {
                String s = word.substring(0, word.length() - 2);
                for (String f : new String[] {"き", "きて", "きた", "きちゃ", "きちゃっ", "こ", "く", "くれ"}) {
                    forms.add(s + f);
                }
            }
        } else if ("vs".equals(kind)) {
            if (word.endsWith("する")) {
                String s = word.substring(0, word.length() - 2);
                for (String f : new String[] {"し", "さ", "せ", "すれ", "しろ"}) forms.add(s + f);
            }
        } else if (kind.startsWith("v5")) {
            String row = GODAN_ROWS.get(last);
            if (row == null) return;
            for (int i = 0; i < row.length(); i++) forms.add(stem + row.charAt(i));
            String onbin = null;
            if ("v5k".equals(kind) || "v5g".equals(kind)) onbin = "い";
            else if ("v5k-s".equals(kind) || "v5t".equals(kind) || "v5r".equals(kind)
                || "v5u".equals(kind) || "v5aru".equals(kind) || "v5r-i".equals(kind) || "v5u-s".equals(kind)) onbin = "っ";
            else if ("v5b".equals(kind) || "v5m".equals(kind) || "v5n".equals(kind)) onbin = "ん";
            if (onbin != null) {
                forms.add(stem + onbin);
                boolean voiced = "v5g".equals(kind) || "v5b".equals(kind) || "v5m".equals(kind) || "v5n".equals(kind);
                forms.add(stem + onbin + (voiced ? "で" : "て"));
                forms.add(stem + onbin + (voiced ? "だ" : "た"));
                forms.add(stem + onbin + (voiced ? "でる" : "てる"));
            }
            if ("v5aru".equals(kind)) forms.add(stem + "い");
        }
    }

    public static String withoutLongVowels(String kana) {
        StringBuilder sb = new StringBuilder(kana.length());
        for (int i = 0; i < kana.length(); i++) {
            char c = kana.charAt(i);
            char prev = sb.length() > 0 ? sb.charAt(sb.length() - 1) : '\0';
            boolean oRow = O_ROW.indexOf(prev) >= 0;
            boolean uRow = U_ROW.indexOf(prev) >= 0;
            if ((c == 'う' && (oRow || uRow)) || (c == 'お' && oRow)) continue;
            sb.append(c);
        }
        return sb.toString();
    }

    public static boolean isFunctionWord(String kana) {
        return FUNCTION_WORDS.contains(kana);
    }

    public static boolean isInflectionAuxiliary(String kana) {
        return INFLECTION_AUXILIARIES.contains(kana);
    }

    public boolean isIrrealisForm(String kana) {
        return commonConj.irrealis.contains(kana) || rareConj.irrealis.contains(kana);
    }

    public boolean canFollow(String previous, String kana) {
        if (isFunctionWord(previous) || previous.endsWith("ー")) return true;
        if ("ん".equals(kana)) {
            return commonConj.inflecting.contains(previous)
                || rareConj.inflecting.contains(previous)
                || commonConj.irrealis.contains(previous)
                || rareConj.irrealis.contains(previous);
        }
        return commonConj.isInflected(previous) || rareConj.isInflected(previous);
    }

    public double commonWordCost(String kana) {
        if (commonWords.contains(kana) || commonConj.forms.contains(kana)) {
            return wordCost(kana);
        }
        return Double.NaN;
    }

    public boolean hasCommonWord(CharSequence kana, int start, int end) {
        return commonWords.contains(kana, start, end) || commonConj.forms.contains(kana, start, end);
    }

    public boolean commonHasPrefix(String kana) {
        return commonWords.hasPrefix(kana) || commonConj.forms.hasPrefix(kana);
    }

    public boolean isRareWord(String kana) {
        return rare.contains(kana) || rareConj.forms.contains(kana);
    }

    public boolean rareHasPrefix(String kana) {
        return rare.hasPrefix(kana) || rareConj.forms.hasPrefix(kana);
    }

    private static double wordCost(String word) {
        if (FUNCTION_WORDS.contains(word)) return FUNCTION_WORD_COST;
        return word.length() >= 2 ? WORD_COST_PER_WORD : SINGLE_KANA_WORD_COST;
    }

    public boolean isCommonJapanese(RomajiDetector romaji, String letters) {
        String lower = Chars.toLowerAscii(letters);
        RomajiDetector.RomajiAnalysis a = romaji.analyzeFragment(lower);
        if (!a.isValid || (!a.partial.isEmpty() && !"n".equals(a.partial))) return false;
        String kana = a.kana + ("n".equals(a.partial) ? "ん" : "");
        if (kana.length() < 2) return false;
        return segmentCost(kana) <= kana.length() / 2.0;
    }

    private double segmentCost(String kana) {
        int n = kana.length();
        double[] cost = new double[n + 1];
        for (int i = 1; i <= n; i++) {
            cost[i] = Double.MAX_VALUE;
            int maxLen = Math.min(i, maxCommonLength);
            for (int len = maxLen; len >= 1; len--) {
                String piece = kana.substring(i - len, i);
                double step;
                if (commonWords.contains(piece) || commonConj.forms.contains(piece)) {
                    step = wordCost(piece);
                } else if (len == 1) {
                    char c = piece.charAt(0);
                    step = (c == 'ー' || c == 'っ') ? 0.5 : 3.0;
                } else {
                    continue;
                }
                double cand = cost[i - len] + step;
                if (cand < cost[i]) cost[i] = cand;
            }
        }
        return cost[n];
    }
}
