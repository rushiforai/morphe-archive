package app.yydarlinker.aicaptions;

import org.json.JSONArray;
import org.json.JSONObject;

/** Extracts provider reasoning signals and filters only leading, inline reasoning blocks. */
final class ProviderReply {
    private static final String THINK = "<think>", THOUGHT = "<thought>";

    private final StringBuilder candidate = new StringBuilder();
    private final StringBuilder content = new StringBuilder();
    private int tagStart, closingMatch;
    private String closing;
    private boolean body, reasoning;

    void accept(JSONObject message) {
        if (message == null) return;
        reasoning |= nonEmpty(message.opt("reasoning_content")) || nonEmpty(message.opt("reasoning"));
        Object value = message.opt("content");
        if (value instanceof String text) append(text);
        if (value instanceof JSONArray parts) {
            for (int i = 0; i < parts.length(); i++) {
                JSONObject part = parts.optJSONObject(i);
                if (part == null) continue;
                switch (part.optString("type")) {
                    case "thinking", "reasoning" -> reasoning = true;
                    case "text" -> {
                        if (part.opt("text") instanceof String text) append(text);
                    }
                    default -> { }
                }
            }
        }
    }

    void usage(JSONObject usage) {
        JSONObject details = usage == null ? null : usage.optJSONObject("completion_tokens_details");
        reasoning |= details != null && details.optLong("reasoning_tokens", 0) > 0;
    }

    private static boolean nonEmpty(Object value) {
        if (value == null || value == JSONObject.NULL) return false;
        if (value instanceof String text) return !text.isEmpty();
        if (value instanceof JSONArray array) return array.length() > 0;
        if (value instanceof JSONObject object) return object.length() > 0;
        return Boolean.TRUE.equals(value);
    }

    private void append(String text) {
        int i = 0;
        while (!body && i < text.length()) {
            char c = text.charAt(i++);
            if (closing != null) {
                if (c == closing.charAt(closingMatch)) {
                    if (++closingMatch == closing.length()) {
                        closing = null;
                        closingMatch = 0;
                    }
                } else {
                    closingMatch = c == '<' ? 1 : 0;
                }
                continue;
            }
            candidate.append(c);
            if (tagStart == candidate.length() - 1 && Character.isWhitespace(c)) {
                tagStart++;
                continue;
            }
            String tag = candidate.substring(tagStart);
            if (tag.equals(THINK) || tag.equals(THOUGHT)) {
                reasoning = true;
                closing = tag.equals(THINK) ? "</think>" : "</thought>";
                candidate.setLength(0);
                tagStart = 0;
            } else if (!THINK.startsWith(tag) && !THOUGHT.startsWith(tag)) {
                body = true;
                content.append(candidate);
                candidate.setLength(0);
            }
        }
        if (body) content.append(text, i, text.length());
    }

    boolean reasoning() {
        return reasoning;
    }

    boolean unclosed() {
        return closing != null;
    }

    CharSequence prefix() {
        return content;
    }

    String content() {
        return candidate.length() == 0 ? content.toString() : candidate.toString();
    }
}
