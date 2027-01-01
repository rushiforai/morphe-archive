// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Word-level classification (English dictionary, SCOWL common words, proper nouns, readable English,
 * technical terms, Japanese-origin loanwords, hyphenated English, Japanese names, user dictionary).
 * Ported from Meltype's WordJudge.
 */
public final class WordJudge {
    public static final String[] SURU_FORMS = {
        "する", "すれ", "した", "して", "しま", "しな", "しよ", "しと", "しちゃ", "しろ", "され", "させ", "せず"
    };

    private static final Set<String> HYPHEN_PREFIXES = new HashSet<>(Arrays.asList(
        "e", "x", "re", "co", "ex", "non", "anti", "semi", "multi", "pre", "sub", "post", "mid", "self", "well"
    ));

    private static final Set<String> HYPHENATED_WORDS = new HashSet<>(Arrays.asList(
        "bio-break", "co-op", "re-do", "x-ray", "t-shirt", "wi-fi", "hi-fi", "lo-fi", "sci-fi",
        "e-book", "e-sports", "k-pop", "j-pop", "j-rock", "j-core", "p-hub", "talk-admin",
        "r-18", "sub-6", "gpt-6.7", "a-z", "u-turn", "check-in", "log-in", "sign-in",
        "add-on", "plug-in", "built-in", "follow-up", "set-up", "pop-up", "drop-down",
        "blu-ray", "binge-watch", "ad-blocker"
    ));

    public static final Set<String> NUMERIC_HYPHENATED_WORDS = new HashSet<>(Arrays.asList(
        "r-18", "sub-6", "gpt-6.7"
    ));

    public final RomajiDetector romaji;
    public final JapaneseLexicon lexicon;
    public final ProperNouns properNouns;
    private final WordList englishDict;
    private final PackedWordSet commonEnglishWords;
    private final WordList readableEnglish;
    private final Set<String> boundPrefixes;
    private final Set<String> japaneseOriginWords;
    private final Set<String> technicalEnglishWords;
    private final Set<String> mathFunctions;
    private final Set<String> japaneseDictKana;

    // Optional dynamic readings from Gboard user_dictionary.db (short-reading / user words)
    private volatile Set<String> userJapanese = Collections.emptySet();
    private volatile Set<String> userJapanesePrefixes = Collections.emptySet();
    private volatile Set<String> userRawKeys = Collections.emptySet();
    private volatile Set<String> userSpelled = Collections.emptySet();

    public WordJudge(DictionaryLoader loader, RomajiDetector romaji, JapaneseLexicon lexicon) {
        this.romaji = romaji;
        this.lexicon = lexicon;
        this.properNouns = ProperNouns.load(loader, romaji);

        String englishText = loader.read("english.txt");
        List<String> engWords = new ArrayList<>(DictionaryLoader.parseWords(englishText));
        engWords.addAll(properNouns.lowercaseWords());
        this.englishDict = new WordList(engWords);
        this.commonEnglishWords = PackedWordSet.fromLines(loader.read("english-words.txt"));
        this.readableEnglish = new WordList(DictionaryLoader.parseWords(loader.read("english-readable.txt")));
        this.boundPrefixes = new HashSet<>(DictionaryLoader.parseWords(loader.read("english-prefixes.txt")));
        this.japaneseOriginWords = parseEnglishSection(englishText, "日本語由来");
        this.technicalEnglishWords = parseEnglishSection(englishText, "技術用語");
        this.mathFunctions = parseEnglishSection(englishText, "数式の関数");

        Set<String> jpKana = new HashSet<>();
        for (String w : DictionaryLoader.parseWords(loader.read("japanese.txt"))) {
            RomajiDetector.RomajiAnalysis a = romaji.analyzeWord(w);
            if (a.isValid && a.partial.isEmpty()) jpKana.add(a.kana);
        }
        this.japaneseDictKana = jpKana;
    }

    /** [spelled]: words registered in Panta with their letters for a reading, all small. */
    public void updateUserDictionary(Collection<String> keys, Collection<String> spelled) {
        userSpelled = spelled == null ? Collections.emptySet() : new HashSet<>(spelled);
        if (keys == null || keys.isEmpty()) {
            userJapanese = Collections.emptySet();
            userJapanesePrefixes = Collections.emptySet();
            userRawKeys = Collections.emptySet();
            return;
        }
        Set<String> kanaSet = new HashSet<>();
        Set<String> prefixes = new HashSet<>();
        Set<String> rawSet = new HashSet<>();
        for (String k : keys) {
            if (k == null || k.isEmpty()) continue;
            String lower = k.toLowerCase(Locale.ROOT);
            rawSet.add(lower);
            String kana = null;
            if (Chars.allHiraganaOrLongMark(k)) {
                kana = k;
            } else if (Chars.allAsciiLower(lower)) {
                RomajiDetector.RomajiAnalysis a = romaji.analyzeWord(lower);
                if (a.isValid && a.partial.isEmpty()) kana = a.kana;
            }
            if (kana != null && !kana.isEmpty()) {
                kanaSet.add(kana);
                for (int i = 1; i <= kana.length(); i++) prefixes.add(kana.substring(0, i));
            }
        }
        userJapanese = kanaSet;
        userJapanesePrefixes = prefixes;
        userRawKeys = rawSet;
    }

    public boolean isUserJapanese(String kana) {
        return userJapanese.contains(kana);
    }

    public boolean hasUserJapanesePrefix(String kana) {
        return userJapanesePrefixes.contains(kana);
    }

    public boolean isUserSpelled(String lower) {
        return userSpelled.contains(lower);
    }

    public boolean isUserShortcutKey(String lowerRaw) {
        return userRawKeys.contains(lowerRaw);
    }

    private static Set<String> parseEnglishSection(String text, String marker) {
        Set<String> words = new HashSet<>();
        boolean inSection = false;
        for (String rawLine : text.split("\n")) {
            String line = rawLine.endsWith("\r") ? rawLine.substring(0, rawLine.length() - 1) : rawLine;
            if (line.startsWith("# ---")) {
                inSection = line.contains(marker);
                continue;
            }
            if (!inSection || line.startsWith("#")) continue;
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                inSection = false;
                continue;
            }
            for (String w : trimmed.split(" +")) {
                if (!w.isEmpty()) words.add(w);
            }
        }
        return words;
    }

    public int mathFunctionNameEnd(LanguageMemory.View learning, String lowerText, int start) {
        if (!Chars.isAsciiLower(lowerText.charAt(start))
            || (start > 0 && Chars.isAsciiLetterOrDigit(lowerText.charAt(start - 1)))) {
            return -1;
        }
        int end = start + 1;
        while (end < lowerText.length() && Chars.isAsciiLower(lowerText.charAt(end))) end++;
        if (end == lowerText.length() || lowerText.charAt(end) != '(') return -1;
        String name = lowerText.substring(start, end);
        return mathFunctions.contains(name) && !Boolean.FALSE.equals(learning.get(name)) ? end : -1;
    }

    public boolean isJapaneseOriginWord(String lower) {
        return japaneseOriginWords.contains(lower);
    }

    public boolean isTechnicalEnglishWord(String lower) {
        return technicalEnglishWords.contains(lower);
    }

    public boolean isCommonEnglishWord(String lower) {
        return commonEnglishWords.contains(lower);
    }

    public boolean isListedEnglishWord(LanguageMemory.View learning, String lower) {
        if (lower.length() < 2) return false;
        Boolean learned = learning.get(lower);
        if (learned != null) return learned;
        return englishDict.containsWord(lower) || properNouns.contains(lower);
    }

    public boolean isKnownEnglishWord(LanguageMemory.View learning, String word) {
        String lower = Chars.toLowerAscii(word);
        if (lower.length() < 3 || !Chars.allAsciiLower(lower)) return false;
        Boolean learned = learning.get(lower);
        if (learned != null) return learned;
        if (englishDict.containsWord(lower) || properNouns.contains(lower) || isUserSpelled(lower)
            || (lower.length() >= 4 && isCommonEnglishWord(lower))) {
            return true;
        }
        if (lower.length() >= 4 && readableEnglish.containsWord(lower)) return true;
        return isPediaEnglishWord(lower);
    }

    // Short words the English dictionary leaves out; its common-word list has them, but also
    // what typos leave over (ms, mas, rim).
    private static final Set<String> SHORT_WORDS = new HashSet<>(Arrays.asList(
        "ad", "apk", "arm", "bar", "bed", "cup", "fan", "fax", "fly", "gas", "gym", "hat", "hub", "ice",
        "jal", "jpg", "jr", "kg", "km", "nhk", "ntt", "pen", "pet", "pin", "pot", "sea", "sky", "sun", "tab",
        "tea", "usj", "war", "zip"));

    /** Panta: how many of the first letters are an English word a typo correction leaves alone. */
    public int typoWordEnd(LanguageMemory.View learning, String raw, boolean english) {
        String lower = Chars.toLowerAscii(raw);
        if (english && (!lower.equals(raw) || !Chars.allAsciiLower(lower) || isTypoSafeWord(learning, lower))) {
            return raw.length();
        }
        for (int i = 2; i <= 10 && i + 1 < lower.length(); i++) {
            if (!lower.startsWith("wo", i)) continue;
            String word = lower.substring(0, i);
            if (english ? isTypoSafeWord(learning, word) : isListedEnglishWord(learning, word)) return i;
        }
        return 0;
    }

    /**
     * Panta: whether the letter at {@code at}, which breaks the romaji of {@code raw}, is one of an
     * English word: the letters up to it start one (googl), a word being typed at the end has it
     * (kyouhastora), or a whole word anywhere (tenkidagooglekaisya). Words of five letters or more:
     * shorter ones turn up in Japanese with a slip.
     */
    public boolean breaksInEnglish(LanguageMemory.View learning, String raw, int at) {
        String lower = Chars.toLowerAscii(raw);
        int len = lower.length();
        if (at >= 3 && commonEnglishWords.hasPrefix(lower, 0, at + 1)) return true;
        for (int i = Math.max(0, len - commonEnglishWords.maxLength()); i <= at && len - i >= 5; i++) {
            if (commonEnglishWords.hasPrefix(lower, i, len)) return true;
        }
        for (int i = Math.max(0, at - 19); i <= at; i++) {
            for (int end = Math.max(at + 1, i + 5); end <= Math.min(len, i + 20); end++) {
                String word = lower.substring(i, end);
                if (commonEnglishWords.contains(word) || isTypoSafeWord(learning, word)) return true;
            }
        }
        return false;
    }

    private boolean isTypoSafeWord(LanguageMemory.View learning, String lower) {
        return isListedEnglishWord(learning, lower) || isKnownEnglishWord(learning, lower)
            || SHORT_WORDS.contains(lower);
    }

    private static boolean isPediaEnglishWord(String lower) {
        int stem = lower.endsWith("pedias") ? 6 : (lower.endsWith("pedia") ? 5 : 0);
        if (stem == 0 || lower.length() < stem) return false;
        return lower.length() == stem || lower.length() - stem >= 3;
    }

    public static boolean isSuruForm(String kana) {
        if (!Chars.allHiraganaOrLongMark(kana)) return false;
        for (String form : SURU_FORMS) {
            if (kana.startsWith(form)) return true;
        }
        return false;
    }

    public boolean isHyphenatedEnglishWord(LanguageMemory.View learning, String lower) {
        if (HYPHENATED_WORDS.contains(lower)) return true;
        int dash = lower.indexOf('-');
        if (dash <= 0 || lower.indexOf('-', dash + 1) >= 0) return false;
        String rest = lower.substring(dash + 1);
        if (!HYPHEN_PREFIXES.contains(lower.substring(0, dash)) || rest.length() < 3
            || !Chars.allAsciiLower(rest) || !isLatticeEnglishWord(learning, rest)) {
            return false;
        }
        RomajiDetector.RomajiAnalysis a = romaji.analyzeFragment(rest);
        return !(a.isValid && a.partial.isEmpty()) || isListedEnglishWord(learning, rest);
    }

    public boolean isJapaneseName(String span) {
        if (span.length() < 2) return false;
        for (int i = 1; i < span.length(); i++) {
            if (!Chars.isAsciiLower(span.charAt(i))) return false;
        }
        String reading = romaji.convertLenient(Chars.toLowerAscii(span), true);
        if (!Chars.allHiragana(reading)) return false;
        return lexicon.names.contains(JapaneseLexicon.withoutLongVowels(reading));
    }

    public boolean isWordCasing(String span) {
        boolean anyUpperAfterFirst = false;
        for (int i = 1; i < span.length(); i++) {
            if (Chars.isAsciiUpper(span.charAt(i))) {
                anyUpperAfterFirst = true;
                break;
            }
        }
        if (!anyUpperAfterFirst || Chars.allAsciiUpper(span)) return true;
        return span.equals(properNouns.canonical(Chars.toLowerAscii(span)));
    }

    public boolean isLowercaseJapaneseProperNoun(LanguageMemory.View learning, String span) {
        if (!Chars.allAsciiLower(span) || learning.get(span) != null || !properNouns.contains(span)) {
            return false;
        }
        return japaneseDictKana.contains(romaji.convertLenient(span, true));
    }

    public boolean isLatticeEnglishWord(LanguageMemory.View learning, String lower) {
        Boolean learned = learning.get(lower);
        if (learned != null) return learned;
        if (lower.length() == 1) {
            char c = lower.charAt(0);
            return c == 'a' || c == 'i' || c == 'u' || c == 'r';
        }
        if (englishDict.containsWord(lower) || properNouns.contains(lower) || isUserSpelled(lower)
            || isCommonEnglishWord(lower) || readableEnglish.containsWord(lower)) {
            return true;
        }
        if (lower.length() >= 4 && lower.charAt(lower.length() - 1) == 's'
            && englishDict.containsWord(lower.substring(0, lower.length() - 1))) {
            return true;
        }
        return isPediaEnglishWord(lower);
    }

    public boolean isDictionaryWord(String lower) {
        return englishDict.containsWord(lower);
    }

    public boolean isEnglishPrefix(String span) {
        return span.length() >= 2 && englishDict.hasPrefix(span);
    }

    public boolean isReadableEnglish(String lower) {
        return readableEnglish.containsWord(lower);
    }

    public boolean isEnglishBoundPrefix(String lower) {
        return boundPrefixes.contains(lower);
    }
}
