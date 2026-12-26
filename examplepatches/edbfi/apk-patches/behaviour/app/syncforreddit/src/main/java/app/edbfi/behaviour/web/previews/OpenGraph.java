// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.web.previews;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The images a page names for link previews in its head, best first ({@code og:image}, then its
 * {@code secure_url} and {@code url}, then {@code twitter:image} and {@code twitter:image:src}), read from the page's
 * head as fetched. {@code WebsitePreviews} fetches the page and resolves the links; this only reads the HTML.
 */
public final class OpenGraph {
    /** How much of a page to read, at most: the preview image is named in its head. */
    public static final int MAX_HEAD_BYTES = 256 * 1024;
    // Most heads are far smaller than the most read, so the buffer starts at this and doubles.
    private static final int FIRST_HEAD_BYTES = 32 * 1024;

    // The meta tags that name a page's preview image, best first.
    private static final String[] IMAGE_TAGS = {"og:image", "og:image:secure_url", "og:image:url", "twitter:image", "twitter:image:src"};
    private static final Pattern ENTITY = Pattern.compile("&(#[0-9]{1,7}|#[xX][0-9A-Fa-f]{1,6}|[A-Za-z]{2,6});");
    private static final Map<String, String> NAMED = new HashMap<>();

    static {
        NAMED.put("amp", "&");
        NAMED.put("lt", "<");
        NAMED.put("gt", ">");
        NAMED.put("quot", "\"");
        NAMED.put("apos", "'");
        NAMED.put("nbsp", " ");
    }

    private OpenGraph() {}

    public static boolean isHtml(String contentType) {
        if (contentType == null) return false;
        String type = contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        return type.equals("text/html") || type.equals("application/xhtml+xml");
    }

    /**
     * A tag's attributes, names lowercased, the first of each name kept. Read by hand, not by a pattern, so a hostile
     * tag (a long name, an unclosed quote) costs no more than its length.
     */
    public static Map<String, String> attributes(String tag) {
        Map<String, String> attributes = new HashMap<>();
        int length = tag.length();
        int at = 0;
        while (at < length) {
            char c = tag.charAt(at);
            if (Character.isWhitespace(c) || c == '/') {
                at++;
                continue;
            }
            int nameStart = at;
            while (at < length && !Character.isWhitespace(tag.charAt(at)) && tag.charAt(at) != '=' && tag.charAt(at) != '/') at++;
            String name = tag.substring(nameStart, at).toLowerCase(Locale.ROOT);
            while (at < length && Character.isWhitespace(tag.charAt(at))) at++;
            String value = "";
            if (at < length && tag.charAt(at) == '=') {
                at++;
                while (at < length && Character.isWhitespace(tag.charAt(at))) at++;
                if (at < length && (tag.charAt(at) == '"' || tag.charAt(at) == '\'')) {
                    int close = tag.indexOf(tag.charAt(at), at + 1);
                    if (close < 0) close = length;
                    value = tag.substring(at + 1, close);
                    at = close + 1;
                } else {
                    int valueStart = at;
                    while (at < length && !Character.isWhitespace(tag.charAt(at))) at++;
                    value = tag.substring(valueStart, at);
                }
            }
            if (!name.isEmpty() && !attributes.containsKey(name)) attributes.put(name, value);
        }
        return attributes;
    }

    /** The preview images the page's meta tags name, best first, as the page links them: they may be relative to it. */
    public static List<String> images(String html) {
        Map<String, String> found = new HashMap<>();
        // Found by hand, not by a pattern, and matched in the page itself: lowercasing can change its length ("İ"), and
        // with it every index. A tag runs from its '<' to its '>'; one another '<' opens first is unclosed and skipped.
        // Each stretch between two '<' is read once.
        for (int start = html.indexOf('<'), next; start >= 0; start = next) {
            next = html.indexOf('<', start + 1);
            int limit = next < 0 ? html.length() : next;
            int end = -1;
            for (int at = start + 1; at < limit && end < 0; at++) {
                if (html.charAt(at) == '>') end = at;
            }
            boolean meta = html.regionMatches(true, start + 1, "meta", 0, 4)
                    && (start + 5 >= html.length() || !Character.isLetterOrDigit(html.charAt(start + 5)));
            if (end < 0 || !meta) continue;
            Map<String, String> attributes = attributes(html.substring(start + 5, end));
            String key = attributes.containsKey("property") ? attributes.get("property") : attributes.get("name");
            if (key != null) key = key.trim().toLowerCase(Locale.ROOT);
            String content = attributes.get("content");
            // A page may name several images: the first of each kind is the main one.
            if (key != null && content != null && !content.trim().isEmpty() && !found.containsKey(key)) {
                found.put(key, content);
            }
        }
        List<String> images = new ArrayList<>();
        for (String tag : IMAGE_TAGS) {
            if (found.containsKey(tag)) images.add(unescape(found.get(tag)));
        }
        return images;
    }

    /** The text with HTML character references replaced by the characters they stand for. */
    public static String unescape(String text) {
        if (text.indexOf('&') < 0) return text;
        Matcher entity = ENTITY.matcher(text);
        StringBuffer out = new StringBuffer();
        while (entity.find()) {
            String name = entity.group(1);
            String replacement;
            if (name.charAt(0) == '#') {
                boolean hex = name.length() > 1 && (name.charAt(1) == 'x' || name.charAt(1) == 'X');
                int code = Integer.parseInt(name.substring(hex ? 2 : 1), hex ? 16 : 10);
                replacement = Character.isValidCodePoint(code) ? new String(Character.toChars(code)) : entity.group();
            } else {
                replacement = NAMED.get(name.toLowerCase(Locale.ROOT));
                if (replacement == null) replacement = entity.group();
            }
            entity.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        entity.appendTail(out);
        return out.toString();
    }

    /**
     * Reads the page up to its {@code </head>}, at most {@code maxBytes}, and gives up after {@code timeoutMs}: a site
     * that slow is refused.
     */
    public static byte[] readHead(InputStream in, int maxBytes, long timeoutMs) throws IOException {
        long start = System.nanoTime();
        byte[] head = new byte[Math.min(FIRST_HEAD_BYTES, maxBytes)];
        int size = 0;
        while (size < maxBytes) {
            if (System.nanoTime() - start > TimeUnit.MILLISECONDS.toNanos(timeoutMs)) throw new Refused("The page took too long to load");
            if (size == head.length) head = Arrays.copyOf(head, Math.min(size * 2, maxBytes));
            int read = in.read(head, size, head.length - size);
            if (read == -1) break;
            int from = Math.max(0, size - 6);
            size += read;
            if (indexOfHeadEnd(head, from, size) >= 0) break;
        }
        return Arrays.copyOf(head, size);
    }

    private static int indexOfHeadEnd(byte[] bytes, int from, int size) {
        byte[] end = {'<', '/', 'h', 'e', 'a', 'd'};
        outer:
        for (int i = from; i <= size - end.length; i++) {
            for (int j = 0; j < end.length; j++) {
                int b = bytes[i + j];
                if (b >= 'A' && b <= 'Z') b += 'a' - 'A';
                if (b != end[j]) continue outer;
            }
            return i;
        }
        return -1;
    }
}
