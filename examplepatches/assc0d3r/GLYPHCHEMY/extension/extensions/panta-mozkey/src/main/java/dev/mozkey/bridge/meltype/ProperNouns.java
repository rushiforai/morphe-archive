// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * English proper nouns and canonical casing (GitHub, iPhone, macOS, .NET, Node.js).
 * Ported from Meltype's ProperNouns.
 */
public final class ProperNouns {
    private final Map<String, String> canonical = new HashMap<>();
    private final WordList words;

    private ProperNouns(Map<String, String> canonical) {
        this.canonical.putAll(canonical);
        this.words = new WordList(canonical.keySet());
    }

    public static ProperNouns load(DictionaryLoader loader, RomajiDetector romaji) {
        Map<String, String> map = new HashMap<>();
        // propernouns.txt loaded after brands.txt so propernouns.txt casing wins (Asus, Nvidia)
        addText(map, loader.read("brands.txt"), null);
        addText(map, loader.read("propernouns.txt"), null);
        addText(map, loader.read("countries.txt"), romaji);
        return new ProperNouns(map);
    }

    private static void addText(Map<String, String> map, String text, RomajiDetector excludeReadableRomaji) {
        for (String line : DictionaryLoader.linesWithoutComments(text)) {
            int len = line.length();
            int i = 0;
            while (i < len) {
                while (i < len && isSep(line.charAt(i))) i++;
                int start = i;
                while (i < len && !isSep(line.charAt(i))) i++;
                if (i <= start) continue;
                String word = line.substring(start, i);
                if (!allPrintableAscii(word)) continue;
                String lower = word.toLowerCase(Locale.ROOT);
                if (excludeReadableRomaji != null) {
                    RomajiDetector.RomajiAnalysis a = excludeReadableRomaji.analyze(lower);
                    if (a.isValid && (a.partial.isEmpty() || "n".equals(a.partial))) continue;
                }
                map.put(lower, word);
            }
        }
    }

    private static boolean isSep(char c) {
        return c == ' ' || c == '\t' || c == '\r' || c == ',';
    }

    private static boolean allPrintableAscii(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c <= ' ' || c >= 0x7f) return false;
        }
        return !s.isEmpty();
    }

    public Collection<String> lowercaseWords() {
        return canonical.keySet();
    }

    public boolean contains(String lower) {
        return canonical.containsKey(lower);
    }

    public boolean contains(CharSequence text, int start, int end) {
        return words.containsWord(text, start, end);
    }

    public boolean hasPrefix(CharSequence text, int start, int end) {
        return words.hasPrefix(text, start, end);
    }

    public String canonical(String lower) {
        return canonical.get(lower);
    }

    /**
     * Auto-corrects all-lowercase mixed-internal-upper proper nouns (iphone -> iPhone, github -> GitHub,
     * macos -> macOS, iphone's -> iPhone's). Leaves single-capital (Google) or ALL-CAPS (LINE) alone.
     */
    public String autoCanonical(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        if (raw.endsWith("'s")) {
            String stem = autoCanonical(raw.substring(0, raw.length() - 2));
            return stem != null ? stem + "'s" : null;
        }
        String word = canonical.get(raw);
        return (word != null && isMixedInternalUpper(word)) ? word : null;
    }

    private static boolean isMixedInternalUpper(String word) {
        boolean hasLower = false;
        boolean hasInternalUpper = false;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (Chars.isAsciiLower(c)) hasLower = true;
            else if (i > 0 && Chars.isAsciiUpper(c)) hasInternalUpper = true;
        }
        return hasLower && hasInternalUpper;
    }
}
