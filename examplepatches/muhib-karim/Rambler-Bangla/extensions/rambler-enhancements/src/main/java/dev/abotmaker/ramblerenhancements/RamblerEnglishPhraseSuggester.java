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

/** Matches English phrases and sentence endings against the current line only. */
public final class RamblerEnglishPhraseSuggester {
    private static final Map<String, String[]> PHRASES = phrases();

    private RamblerEnglishPhraseSuggester() {}

    public static List<RamblerBanglaContextSuggester.ContextSuggestion> suggest(CharSequence beforeCursor, int limit) {
        List<RamblerBanglaContextSuggester.ContextSuggestion> out = new ArrayList<>();
        if (beforeCursor == null || limit <= 0) return out;
        String text = beforeCursor.toString();
        int end = skipSpaces(text, text.length());
        int start = wordStart(text, end);
        if (start == end) return out;
        String last = text.substring(start, end);
        boolean append = end < text.length();
        String[] continuations = lookup(text, end);
        // Keep a chip available as the user starts its first word: "I wanted to sa" → "say that".
        boolean partial = continuations == null && !append;
        if (partial) continuations = lookup(text, skipSpaces(text, start));
        if (continuations == null) return out;
        for (String phrase : continuations) {
            if (out.size() >= limit) break;
            if (partial && (last.length() >= phrase.length() || !phrase.regionMatches(true, 0, last, 0, last.length()))) continue;
            String commit = append ? phrase : last + (partial ? phrase.substring(last.length()) : " " + phrase);
            out.add(new RamblerBanglaContextSuggester.ContextSuggestion(phrase, commit, append ? 0 : last.length()));
        }
        return out;
    }

    private static String[] lookup(String text, int end) {
        String key = "";
        String[] best = null;
        for (int n = 0; n < 3 && end > 0; n++) {
            int start = wordStart(text, end);
            if (start == end) break;
            String word = text.substring(start, end).replace('\u2019', '\'').toLowerCase(Locale.US);
            key = key.isEmpty() ? word : word + " " + key;
            String[] match = PHRASES.get(key);
            if (match != null) best = match;
            end = skipSpaces(text, start);
        }
        return best;
    }

    private static int skipSpaces(String text, int end) {
        while (end > 0 && (text.charAt(end - 1) == '\t' || Character.getType(text.charAt(end - 1)) == Character.SPACE_SEPARATOR)) end--;
        return end;
    }

    private static int wordStart(String text, int end) {
        int start = end;
        while (start > 0) {
            char c = text.charAt(start - 1);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || c == '\'' || c == '\u2019') start--;
            else if (Character.isWhitespace(c) || Character.isSpaceChar(c) || "(\"“".indexOf(c) >= 0) break;
            else return end;
        }
        return start;
    }

    private static Map<String, String[]> phrases() {
        Map<String, String[]> map = new LinkedHashMap<>();
        map.put("i wanted to", new String[]{"say that", "let you know", "ask you", "tell you that", "say thank you."});
        map.put("wanted to say", new String[]{"thank you.", "that I appreciate it.", "that I'm sorry."});
        map.put("to say that", new String[]{"I really appreciate it.", "I'm sorry.", "you were right."});
        map.put("tell you that", new String[]{"I'm on my way.", "I'll be there soon."});
        map.put("to ask you", new String[]{"a quick question.", "if you're free today."});
        map.put("i want to", new String[]{"let you know", "talk about", "make sure"});
        map.put("i need to", new String[]{"check this", "let you know", "finish this"});
        map.put("i would like", new String[]{"to know", "to ask you", "to thank you"});
        map.put("would like to", new String[]{"thank you for your help.", "schedule a call.", "ask a question."});
        map.put("i'd like to", map.get("would like to"));
        map.put("thank you", new String[]{"so much", "for your help", "very much"});
        map.put("thank you for", new String[]{"getting back to me.", "your help.", "your time."});
        map.put("thanks for", map.get("thank you for"));
        map.put("let me", new String[]{"know", "check", "think about it"});
        map.put("let me know", new String[]{"what you think.", "if that works for you.", "when you're free."});
        map.put("let you know", new String[]{"that I'm running late.", "that I got your message."});
        map.put("can you", new String[]{"please", "help me", "let me know"});
        map.put("could you", new String[]{"please", "help me", "send it"});
        map.put("could you please", new String[]{"send me the link?", "give me a call?", "check this for me?"});
        map.put("can you please", map.get("could you please"));
        map.put("looking forward", new String[]{"to hearing from you", "to it"});
        map.put("looking forward to", new String[]{"hearing from you.", "seeing you soon.", "working with you."});
        map.put("please let", new String[]{"me know", "us know"});
        map.put("i will", new String[]{"let you know", "check and reply", "be there"});
        map.put("i'll", map.get("i will"));
        map.put("i am", new String[]{"on my way", "working on it", "available now"});
        map.put("i'm", map.get("i am"));
        map.put("i hope", new String[]{"you're doing well.", "this helps.", "you feel better soon."});
        map.put("sorry for", new String[]{"the late reply.", "the confusion.", "keeping you waiting."});
        map.put("how are", new String[]{"you", "you doing"});
        map.put("see you", new String[]{"soon", "later", "tomorrow"});
        map.put("talk to", new String[]{"you soon", "you later"});
        map.put("on my", new String[]{"way now", "way home"});
        return map;
    }
}
