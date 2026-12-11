package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Romaji to hiragana by longest match, following the common Mozc romaji table. */
final class GboardRomajiKana {
    private static final Map<String, String> TABLE = new HashMap<String, String>();
    private static final int MAX_KEY = 4;

    static {
        String[] vowels = {"a", "i", "u", "e", "o"};
        row("", "あいうえお", vowels);
        row("k", "かきくけこ", vowels);
        row("s", "さしすせそ", vowels);
        row("t", "たちつてと", vowels);
        row("n", "なにぬねの", vowels);
        row("h", "はひふへほ", vowels);
        row("m", "まみむめも", vowels);
        row("r", "らりるれろ", vowels);
        row("g", "がぎぐげご", vowels);
        row("z", "ざじずぜぞ", vowels);
        row("d", "だぢづでど", vowels);
        row("b", "ばびぶべぼ", vowels);
        row("p", "ぱぴぷぺぽ", vowels);
        row("x", "ぁぃぅぇぉ", vowels);
        row("l", "ぁぃぅぇぉ", vowels);
        put("ya", "や"); put("yu", "ゆ"); put("yo", "よ"); put("ye", "いぇ");
        put("wa", "わ"); put("wi", "うぃ"); put("we", "うぇ"); put("wo", "を");
        put("nn", "ん"); put("n'", "ん"); put("xn", "ん");
        put("shi", "し"); put("chi", "ち"); put("tsu", "つ"); put("ji", "じ"); put("fu", "ふ");
        put("xtu", "っ"); put("ltu", "っ"); put("xtsu", "っ"); put("ltsu", "っ");
        put("xya", "ゃ"); put("xyu", "ゅ"); put("xyo", "ょ");
        put("lya", "ゃ"); put("lyu", "ゅ"); put("lyo", "ょ");
        put("xwa", "ゎ"); put("lwa", "ゎ");
        put("-", "ー");
        String[] small = {"ゃ", "ぃ", "ゅ", "ぇ", "ょ"};
        String[] yVowels = {"ya", "yi", "yu", "ye", "yo"};
        for (String[] pair : new String[][] {
                {"k", "き"}, {"s", "し"}, {"t", "ち"}, {"c", "ち"}, {"n", "に"}, {"h", "ひ"},
                {"m", "み"}, {"r", "り"}, {"g", "ぎ"}, {"z", "じ"}, {"j", "じ"}, {"d", "ぢ"},
                {"b", "び"}, {"p", "ぴ"}}) {
            palatal(pair[0], pair[1], yVowels, small);
        }
        String[] hVowels = {"ha", "hi", "hu", "he", "ho"};
        palatal("s", "し", hVowels, small);
        palatal("c", "ち", hVowels, small);
        put("sha", "しゃ"); put("shu", "しゅ"); put("sho", "しょ"); put("she", "しぇ");
        put("cha", "ちゃ"); put("chu", "ちゅ"); put("cho", "ちょ"); put("che", "ちぇ");
        put("ja", "じゃ"); put("ju", "じゅ"); put("jo", "じょ"); put("je", "じぇ");
        put("fa", "ふぁ"); put("fi", "ふぃ"); put("fe", "ふぇ"); put("fo", "ふぉ");
        put("va", "ゔぁ"); put("vi", "ゔぃ"); put("vu", "ゔ"); put("ve", "ゔぇ"); put("vo", "ゔぉ");
        put("thi", "てぃ"); put("dhi", "でぃ"); put("twu", "とぅ"); put("dwu", "どぅ");
        put("tsa", "つぁ"); put("tsi", "つぃ"); put("tse", "つぇ"); put("tso", "つぉ");
    }

    private GboardRomajiKana() {
    }

    private static void row(String consonant, String kana, String[] vowels) {
        for (int index = 0; index < vowels.length; index++) {
            put(consonant + vowels[index], String.valueOf(kana.charAt(index)));
        }
    }

    private static void palatal(String consonant, String base, String[] suffixes, String[] small) {
        for (int index = 0; index < suffixes.length; index++) {
            put(consonant + suffixes[index], base + small[index]);
        }
    }

    private static void put(String romaji, String kana) {
        TABLE.put(romaji, kana);
    }

    /** Converts romaji to hiragana; letters that form no kana are kept as they are. */
    static String toHiragana(String romaji) {
        String input = romaji.toLowerCase(Locale.ROOT);
        StringBuilder out = new StringBuilder();
        int index = 0;
        while (index < input.length()) {
            char current = input.charAt(index);
            if (index + 1 < input.length() && current == input.charAt(index + 1)
                    && isConsonant(current) && current != 'n') {
                out.append('っ');
                index++;
                continue;
            }
            String kana = null;
            int length = 0;
            for (int size = Math.min(MAX_KEY, input.length() - index); size > 0; size--) {
                kana = TABLE.get(input.substring(index, index + size));
                if (kana != null) {
                    length = size;
                    break;
                }
            }
            if (kana != null) {
                out.append(kana);
                index += length;
                continue;
            }
            if (current == 'n' && (index + 1 == input.length() || !isVowelOrY(input.charAt(index + 1)))) {
                out.append('ん');
            } else {
                out.append(current);
            }
            index++;
        }
        return out.toString();
    }

    private static boolean isConsonant(char c) {
        return c >= 'a' && c <= 'z' && "aiueo".indexOf(c) < 0;
    }

    private static boolean isVowelOrY(char c) {
        return "aiueoy".indexOf(c) >= 0;
    }
}
