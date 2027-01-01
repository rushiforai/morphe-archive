/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.text.Html;

import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Matrix chat formatting for the editor and message renderer. */
final class ChatMarkdown {
    static final String MATRIX_HTML = "org.matrix.custom.html";
    private static final String REDDIT_RICH_TEXT = "com.reddit.rtjson";
    private static final Pattern TOKEN = Pattern.compile(
            "`([^`\\n]+)`|\\*\\*([^*\\n]+)\\*\\*|~~([^~\\n]+)~~"
                    + "|>!([^\\n]+?)!<|(?<!\\*)\\*([^*\\n]+)\\*(?!\\*)"
                    + "|\\[([^\\]\\n]+)\\]\\((https?://[^\\s)\\\"<>]+)\\)"
                    + "|\\^([^\\s^\\n]+)");

    private ChatMarkdown() {}

    static String incomingHtml(JSONObject content) {
        return content != null && MATRIX_HTML.equals(content.optString("format"))
                ? content.optString("formatted_body", null) : null;
    }

    static String incomingRichText(JSONObject content) {
        return content != null && REDDIT_RICH_TEXT.equals(content.optString("format"))
                ? content.optString("formatted_body", null) : null;
    }

    static String html(String text) {
        StringBuilder result = new StringBuilder();
        String[] lines = text.split("\\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (i != 0) result.append("<br/>");
            String line = lines[i];
            if (line.startsWith("> "))
                result.append("<blockquote>").append(inline(line.substring(2)))
                        .append("</blockquote>");
            else if (line.startsWith("* "))
                result.append("&#8226; ").append(inline(line.substring(2)));
            else result.append(inline(line));
        }
        return result.toString();
    }

    private static String inline(String text) {
        Matcher matcher = TOKEN.matcher(text);
        StringBuilder result = new StringBuilder();
        int offset = 0;
        while (matcher.find()) {
            result.append(escape(text.substring(offset, matcher.start())));
            if (matcher.group(1) != null)
                result.append("<code>").append(escape(matcher.group(1))).append("</code>");
            else if (matcher.group(2) != null)
                result.append("<strong>").append(escape(matcher.group(2))).append("</strong>");
            else if (matcher.group(3) != null)
                result.append("<del>").append(escape(matcher.group(3))).append("</del>");
            else if (matcher.group(4) != null)
                result.append("<span data-mx-spoiler>").append(escape(matcher.group(4)))
                        .append("</span>");
            else if (matcher.group(5) != null)
                result.append("<em>").append(escape(matcher.group(5))).append("</em>");
            else if (matcher.group(6) != null)
                result.append("<a href=\"").append(escape(matcher.group(7)))
                        .append("\">").append(escape(matcher.group(6))).append("</a>");
            else result.append("<sup>").append(escape(matcher.group(8)))
                    .append("</sup>");
            offset = matcher.end();
        }
        return result.append(escape(text.substring(offset))).toString();
    }

    private static String escape(String value) {
        return Html.escapeHtml(value).replace("\"", "&quot;")
                .replace("\n", "<br/>");
    }
}
