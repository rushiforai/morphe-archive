/*
 * Offline English next-phrase suggestions for issue #236.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Suggests short English phrase continuations from the words immediately before the cursor. */
public final class RamblerEnglishPhraseSuggester {
    private static final Map<String, String[]> PHRASES = phrases();

    private RamblerEnglishPhraseSuggester() {}

    public static List<RamblerBanglaContextSuggester.ContextSuggestion> suggest(CharSequence beforeCursor, int limit) {
        List<RamblerBanglaContextSuggester.ContextSuggestion> out = new ArrayList<>();
        if (beforeCursor == null || limit <= 0) return out;
        String text = beforeCursor.toString();
        int end = text.length();
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) end--;
        if (end == 0) return out;
        int start = end;
        while (start > 0 && isWordChar(text.charAt(start - 1))) start--;
        String last = text.substring(start, end);
        if (last.isEmpty() || !isAsciiWord(last)) return out;
        String prev = previousWord(text, start);
        String prev2 = prev.isEmpty() ? "" : previousWord(text, wordStart(text, start));
        String[] continuations = null;
        if (!prev.isEmpty() && !prev2.isEmpty()) {
            continuations = PHRASES.get((prev2 + " " + prev + " " + last).toLowerCase(Locale.US));
        }
        if (continuations == null && !prev.isEmpty()) {
            continuations = PHRASES.get((prev + " " + last).toLowerCase(Locale.US));
        }
        if (continuations == null) continuations = PHRASES.get(last.toLowerCase(Locale.US));
        if (continuations == null) return out;
        // After a separator the editor has no active word to replace. Append only the phrase.
        boolean append = end < text.length();
        for (String phrase : continuations) {
            if (out.size() >= limit) break;
            if (phrase == null || phrase.isEmpty()) continue;
            String commit = append ? phrase : last + " " + phrase;
            out.add(new RamblerBanglaContextSuggester.ContextSuggestion(phrase, commit, append ? 0 : last.length()));
        }
        return out;
    }

    private static int wordStart(String text, int wordEnd) {
        int end = wordEnd;
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) end--;
        int start = end;
        while (start > 0 && isWordChar(text.charAt(start - 1))) start--;
        return start;
    }

    private static String previousWord(String text, int lastStart) {
        int end = lastStart;
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) end--;
        int start = wordStart(text, end);
        String word = text.substring(start, end);
        return isAsciiWord(word) ? word : "";
    }

    private static boolean isWordChar(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || c == '\'';
    }

    private static boolean isAsciiWord(String word) {
        if (word == null || word.isEmpty()) return false;
        for (int i = 0; i < word.length(); i++) if (!isWordChar(word.charAt(i))) return false;
        return true;
    }

    private static Map<String, String[]> phrases() {
        Map<String, String[]> map = new LinkedHashMap<>();
        map.put("i wanted to", new String[]{"say that", "let you know", "ask you"});
        map.put("i want to", new String[]{"let you know", "talk about", "make sure"});
        map.put("i need to", new String[]{"check this", "let you know", "finish this"});
        map.put("i would like", new String[]{"to know", "to ask you", "to thank you"});
        map.put("thank you", new String[]{"so much", "for your help", "very much"});
        map.put("let me", new String[]{"know", "check", "think about it"});
        map.put("can you", new String[]{"please", "help me", "let me know"});
        map.put("could you", new String[]{"please", "help me", "send it"});
        map.put("looking forward", new String[]{"to hearing from you", "to it"});
        map.put("please let", new String[]{"me know", "us know"});
        map.put("i will", new String[]{"let you know", "check and reply", "be there"});
        map.put("i am", new String[]{"on my way", "working on it", "available now"});
        map.put("how are", new String[]{"you", "you doing"});
        map.put("see you", new String[]{"soon", "later", "tomorrow"});
        map.put("talk to", new String[]{"you soon", "you later"});
        map.put("on my", new String[]{"way now", "way home"});
        return map;
    }
}
