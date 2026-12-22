/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Post flair as text and emoji parts. Reddit's {@code link_flair_text} spells emojis as codes such as
 * {@code :snoo_hug:}; {@code link_flair_richtext} lists them as {@code {"e":"emoji","a":":snoo_hug:","u":url}}.
 */
final class RAllFlair {
    /** One piece of flair: text, or an emoji image (with its code as the fallback text). */
    static final class Part {
        final String text;
        final String emojiUrl;

        Part(String text, String emojiUrl) {
            this.text = text;
            this.emojiUrl = emojiUrl;
        }

        boolean isEmoji() {
            return emojiUrl != null;
        }
    }

    private static final Pattern EMOJI_CODE = Pattern.compile(":[A-Za-z0-9_+-]+:");

    private RAllFlair() {
    }

    /** Parts from the rich text when it has any, else one text part from the plain text with codes removed. */
    static List<Part> parts(JSONArray richtext, String plainText) {
        List<Part> out = new ArrayList<>();
        if (richtext != null) {
            for (int i = 0; i < richtext.length(); i++) {
                JSONObject o = richtext.optJSONObject(i);
                if (o == null) continue;
                String kind = o.optString("e", "");
                if ("text".equals(kind)) {
                    String t = o.optString("t", "");
                    if (!t.isEmpty()) out.add(new Part(t, null));
                } else if ("emoji".equals(kind)) {
                    String url = o.optString("u", "");
                    if (url.startsWith("https://")) out.add(new Part(o.optString("a", ""), url));
                }
            }
        }
        if (out.isEmpty()) {
            String text = stripCodes(plainText);
            if (!text.isEmpty()) out.add(new Part(text, null));
        }
        return out.isEmpty() ? Collections.emptyList() : out;
    }

    /** The flair's words without emoji codes, for display fallbacks and the keyword filter. */
    static String plainText(List<Part> parts) {
        StringBuilder sb = new StringBuilder();
        for (Part p : parts) {
            if (!p.isEmoji()) sb.append(p.text);
        }
        return collapse(sb.toString());
    }

    static String stripCodes(String text) {
        if (text == null) return "";
        return collapse(EMOJI_CODE.matcher(text).replaceAll(" "));
    }

    private static String collapse(String s) {
        return s.replaceAll("\\s+", " ").trim();
    }
}
