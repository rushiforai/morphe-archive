package dev.jason.gboardpatches.extension.toprowswipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Prefix-triggered snippet offers (wmkeyboard SnippetStarts, a52010807). */
public final class SnippetStarts {
    public static final int MAX_OFFERS = 12;
    public static final int MAX_OFFER_FROM = 6;
    private static final String STRIP = " -./()";

    private SnippetStarts() {}

    public static final class Snippet {
        public final String prefix;
        public final String expansion;
        public final int offerFrom;

        public Snippet(String expansion, int offerFrom) {
            this("", expansion, offerFrom);
        }

        public Snippet(String prefix, String expansion, int offerFrom) {
            this.prefix = prefix == null ? "" : prefix;
            this.expansion = expansion == null ? "" : expansion;
            this.offerFrom = offerFrom;
        }

        public String candidate() {
            return prefix.isEmpty() ? expansion : prefix;
        }
    }

    public static List<Snippet> find(String typed, List<Snippet> snippets) {
        if (typed == null || typed.isEmpty() || containsWhitespace(typed) || snippets == null) {
            return Collections.emptyList();
        }
        List<Snippet> result = new ArrayList<>();
        for (Snippet snippet : snippets) {
            if (snippet == null || result.size() >= MAX_OFFERS) {
                continue;
            }
            if (snippet.offerFrom <= 0 || snippet.offerFrom > MAX_OFFER_FROM) {
                continue;
            }
            if (typed.length() < snippet.offerFrom) {
                continue;
            }
            String expansion = snippet.expansion;
            if (expansion.trim().isEmpty() || expansion.indexOf('{') >= 0) {
                continue;
            }
            String candidate = snippet.candidate();
            if (candidate.isEmpty()) {
                continue;
            }
            String matchTyped = typed;
            String matchCandidate = candidate;
            if (Character.isDigit(typed.charAt(0)) || typed.charAt(0) == '+') {
                matchTyped = stripFormatting(typed);
                matchCandidate = stripFormatting(candidate);
                if (matchTyped.isEmpty()) {
                    continue;
                }
            }
            if (matchCandidate.toLowerCase(Locale.ROOT)
                    .startsWith(matchTyped.toLowerCase(Locale.ROOT))) {
                result.add(snippet);
            }
        }
        return result;
    }

    public static List<Snippet> find(String typed, Snippet... snippets) {
        if (snippets == null || snippets.length == 0) {
            return Collections.emptyList();
        }
        List<Snippet> list = new ArrayList<>(snippets.length);
        Collections.addAll(list, snippets);
        return find(typed, list);
    }

    private static boolean containsWhitespace(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static String stripFormatting(String value) {
        StringBuilder builder = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (STRIP.indexOf(c) < 0) {
                builder.append(c);
            }
        }
        return builder.toString();
    }
}
