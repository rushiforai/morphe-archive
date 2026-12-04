package app.template.extension.fotmob;

import java.net.URI;
import java.util.Locale;

/** Which article links "Open articles in browser" may hand to the browser (pure logic, unit tested). */
final class ArticleLinks {
    private ArticleLinks() {
    }

    /**
     * Whether [url] is an http(s) link to a site other than FotMob. FotMob's own pages are left in the
     * app: a link to fotmob.com would be offered back to FotMob by the system.
     */
    static boolean isExternalWebUrl(String url) {
        if (url == null) return false;
        String trimmed = url.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;
        try {
            String host = new URI(trimmed).getHost();
            if (host == null || host.isEmpty()) return false;
            host = host.toLowerCase(Locale.ROOT);
            return !(host.equals("fotmob.com") || host.endsWith(".fotmob.com"));
        } catch (Exception malformed) {
            return false;
        }
    }
}
