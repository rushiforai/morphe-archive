package app.morphe.extension.newx.utils;

/**
 * Minimal parser for Kotlin data class toString output, e.g.
 *
 * <pre>
 * CanonicalPost(id=123, text=hi, media=[MediaContentImage(imageUrl=..., sourceInfo=SourceInfo(...))])
 * </pre>
 *
 * This parser is intentionally limited to cold paths such as media extraction and diagnostics.
 * Timeline and Compose adapters use patch-time direct bridges instead.
 * Field values are extracted by name; list and object values are matched
 * bracket-for-bracket so nested structures arrive intact. Primitive values
 * run until the next comma.
 */
public final class ToStringParser {

    private ToStringParser() {
    }

    /**
     * Returns the raw value of the first occurrence of {@code fieldName} in a
     * Kotlin data class toString, or null when the field is absent or "null".
     */
    public static String fieldValue(String text, String fieldName) {
        if (text == null || fieldName == null || fieldName.isEmpty()) return null;
        int start = fieldValueStart(text, fieldName);
        if (start < 0 || start >= text.length()) return null;
        int end = valueEnd(text, start);
        return end < 0 ? null : normalize(text.substring(start, end));
    }

    private static int fieldValueStart(String text, String fieldName) {
        String prefix = fieldName + "=";
        int from = 0;
        while (from < text.length()) {
            int idx = text.indexOf(prefix, from);
            if (idx < 0) return -1;
            if (hasFieldBoundaryBefore(text, idx)) {
                return idx + prefix.length();
            }
            from = idx + 1;
        }
        return -1;
    }

    private static boolean hasFieldBoundaryBefore(String text, int index) {
        if (index == 0) return true;
        char prev = text.charAt(index - 1);
        if (prev == '(' || prev == '[') return true;
        if (prev == ' ' && index >= 2 && text.charAt(index - 2) == ',') return true;
        return false;
    }

    /**
     * End of one value atom: nested bracket structures are consumed as a
     * whole; primitive values track balanced parentheses/brackets (so URLs like
     * {@code https://en.wikipedia.org/wiki/Foo_(bar)} or comma-bearing URLs are
     * preserved) and stop at the next {@code , <ident>=} field separator or the
     * enclosing structure's unmatched closing bracket.
     */
    private static int valueEnd(String text, int start) {
        if (start >= text.length()) return start;
        int open = openingBracket(text, start);
        if (open >= 0) {
            char opening = text.charAt(open);
            char closing = matchingClose(opening);
            int depth = 1;
            for (int i = open + 1; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == opening) {
                    depth++;
                } else if (c == closing && --depth == 0) {
                    return i + 1;
                }
            }
            return -1;
        }

        int parenDepth = 0;
        int bracketDepth = 0;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '(') {
                parenDepth++;
            } else if (c == '[') {
                bracketDepth++;
            } else if (c == ')') {
                if (parenDepth > 0) {
                    parenDepth--;
                } else {
                    return i;
                }
            } else if (c == ']') {
                if (bracketDepth > 0) {
                    bracketDepth--;
                } else {
                    return i;
                }
            } else if (c == ',' && parenDepth == 0 && bracketDepth == 0) {
                if (isFieldSeparator(text, i)) {
                    return i;
                }
            }
        }
        return text.length();
    }

    private static boolean isFieldSeparator(String text, int commaIndex) {
        int i = commaIndex + 1;
        if (i >= text.length() || text.charAt(i) != ' ') return false;
        i++;
        if (i >= text.length()) return false;
        char first = text.charAt(i);
        if (!Character.isLetter(first) && first != '_') return false;
        i++;
        while (i < text.length() && isIdentifierPart(text.charAt(i))) {
            i++;
        }
        return i < text.length() && text.charAt(i) == '=';
    }

    /**
     * Bracket that opens a list or object value: a '[' directly, or '(' after
     * a class name, e.g. {@code SourceInfo(...)} or {@code [MediaContentImage(...)]}.
     * Primitives (ids, urls, names) have no bracket and return -1.
     */
    private static int openingBracket(String text, int start) {
        if (start >= text.length()) return -1;
        char first = text.charAt(start);
        if (first == '[') return start;
        if (!Character.isLetter(first)) return -1;

        int i = start + 1;
        while (i < text.length() && isIdentifierPart(text.charAt(i))) i++;
        return i < text.length() && text.charAt(i) == '(' ? i : -1;
    }

    private static boolean isIdentifierPart(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private static char matchingClose(char open) {
        return switch (open) {
            case '(' -> ')';
            case '[' -> ']';
            default -> 0;
        };
    }

    private static String normalize(String value) {
        String trimmed = value.trim();
        return trimmed.equals("null") || trimmed.isEmpty() ? null : trimmed;
    }
}