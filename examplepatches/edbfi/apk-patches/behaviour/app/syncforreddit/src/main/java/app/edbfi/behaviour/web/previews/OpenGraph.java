// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.web.previews;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A website preview's image: the one a page names for link previews in its head ({@code og:image}, then its
 * {@code secure_url} and {@code url}, then {@code twitter:image} and {@code twitter:image:src}), read from the page's
 * head as fetched. Each edition fetches the page; this only reads it.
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
    private static final Pattern SCHEME = Pattern.compile("[A-Za-z][A-Za-z0-9+.-]*://");

    static {
        NAMED.put("amp", "&");
        NAMED.put("lt", "<");
        NAMED.put("gt", ">");
        NAMED.put("quot", "\"");
        NAMED.put("apos", "'");
        NAMED.put("nbsp", " ");
    }

    /** The head of a page as fetched, after redirects. */
    public static final class Page {
        final String url;
        final String contentType;
        final byte[] head;

        public Page(String url, String contentType, byte[] head) {
            this.url = url;
            this.contentType = contentType;
            this.head = head;
        }
    }

    /** Fetches the head of a page, refusing hosts previews must not reach: an edition's client, a fake in tests. */
    public interface Pages {
        Page fetch(String link) throws IOException;
    }

    private OpenGraph() {}

    /** Whether the link is one whose page a preview fetches: https only, as the app's own check requires. */
    public static boolean handles(String link) {
        URI uri = uri(link);
        return uri != null && "https".equalsIgnoreCase(uri.getScheme()) && hasPlainHost(uri);
    }

    /** The host in the link, without user info or port, or null. */
    public static String host(String link) {
        URI uri = uri(link);
        if (uri == null || uri.getRawAuthority() == null) return null;
        String host = uri.getRawAuthority();
        host = host.substring(host.lastIndexOf('@') + 1);
        int port = host.lastIndexOf(':');
        return port > host.lastIndexOf(']') ? host.substring(0, port) : host;
    }

    /**
     * The https image the page at the link names for previews. Throws an IOException when the page can't be read, and
     * another exception when it was read and has none.
     */
    public static String image(String link, Pages pages) throws IOException {
        if (!handles(link)) throw new IllegalArgumentException("Not an https link: " + link);
        Page page = pages.fetch(link);
        if (!isHtml(page.contentType)) throw new IllegalStateException("Not a web page (" + page.contentType + "): " + link);
        String image = imageIn(new String(page.head, StandardCharsets.UTF_8), page.url);
        if (image == null) throw new IllegalStateException("No preview image on " + link);
        return image;
    }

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

    /** The preview image the page's meta tags name, resolved against the page's URL and made https, or null. */
    public static String imageIn(String html, String pageUrl) {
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
        for (String tag : IMAGE_TAGS) {
            String image = absolute(unescape(found.get(tag)), pageUrl);
            if (image != null) return image;
        }
        return null;
    }

    /** The URL resolved against the page's, with http made https, or null unless that is an https URL with a host. */
    public static String absolute(String url, String pageUrl) {
        if (url == null) return null;
        URI base = uri(pageUrl);
        URI resolved = uri(url.trim());
        if (base == null || resolved == null) return null;
        try {
            resolved = base.resolve(resolved);
        } catch (IllegalArgumentException error) {
            return null;
        }
        String scheme = resolved.getScheme() == null ? "" : resolved.getScheme().toLowerCase(Locale.ROOT);
        if (!hasPlainHost(resolved)) return null;
        String rest = resolved.toString().substring(scheme.length());
        // Browsers load an http image on an https page over https too.
        if (scheme.equals("http") || scheme.equals("https")) return "https" + rest;
        return null;
    }

    /** The text with HTML character references replaced by the characters they stand for. */
    public static String unescape(String text) {
        if (text == null || text.indexOf('&') < 0) return text;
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

    /** A host and no user info. URI gives no host for some it can't parse as one (an underscore): the authority holds it. */
    private static boolean hasPlainHost(URI uri) {
        String authority = uri.getRawAuthority();
        return authority != null && !authority.isEmpty() && authority.indexOf('@') < 0;
    }

    /**
     * The link as a URI, with what URI refuses and OkHttp and browsers allow escaped: a space, '|', a '[' outside the
     * host, a '%' that starts no escape, a second '#'.
     */
    private static URI uri(String link) {
        if (link == null) return null;
        byte[] bytes = link.getBytes(StandardCharsets.UTF_8);
        // Where the host starts: "https://host", or "//host" relative to the page's scheme. The scheme is ASCII, so a
        // character's index is its byte's.
        int authority = -1;
        Matcher scheme = SCHEME.matcher(link);
        if (link.startsWith("//")) {
            authority = 2;
        } else if (scheme.lookingAt()) {
            authority = scheme.end();
        }
        int authorityEnd = bytes.length;
        if (authority >= 0) {
            for (int i = authority; i < bytes.length; i++) {
                if (bytes[i] == '/' || bytes[i] == '?' || bytes[i] == '#') {
                    authorityEnd = i;
                    break;
                }
            }
        }
        StringBuilder escaped = new StringBuilder(bytes.length);
        boolean fragment = false;
        for (int i = 0; i < bytes.length; i++) {
            int c = bytes[i] & 0xff;
            boolean inHost = authority >= 0 && i >= authority && i < authorityEnd;
            boolean escape = c <= 0x20 || c >= 0x7f || "\"<>\\^`{|}".indexOf(c) >= 0
                    || ((c == '[' || c == ']') && !inHost)
                    || (c == '%' && !(i + 2 < bytes.length && isHex(bytes[i + 1]) && isHex(bytes[i + 2])))
                    || (c == '#' && fragment);
            if (c == '#') fragment = true;
            if (escape) {
                escaped.append('%').append(Character.toUpperCase(Character.forDigit(c >> 4, 16)))
                        .append(Character.toUpperCase(Character.forDigit(c & 0xf, 16)));
            } else {
                escaped.append((char) c);
            }
        }
        try {
            return new URI(escaped.toString());
        } catch (Exception error) {
            return null;
        }
    }

    private static boolean isHex(byte b) {
        return Character.digit(b, 16) >= 0;
    }
}
