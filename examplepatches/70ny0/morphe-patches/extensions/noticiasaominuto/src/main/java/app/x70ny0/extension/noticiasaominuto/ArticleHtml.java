package app.x70ny0.extension.noticiasaominuto;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Strips in-article web ads and trackers from the HTML the API returns before it is loaded into the
 * article WebView. The article body carries SAPO CPU ad slots and third-party ad and tracking
 * scripts (prebid, Google Publisher Tag and DoubleClick, DoubleVerify, Outbrain, Teads and bidder
 * cookie syncs), wrapped in ad container divs that also render a "PUB" label through CSS. Editorial
 * embeds from Twitter and Dailymotion are preserved.
 */
public final class ArticleHtml {

    // Every script element, self-closing or paired. Non-nesting, so a non-greedy body is safe.
    private static final Pattern SCRIPT =
            Pattern.compile("(?is)<script\\b[^>]*?(?:/>|>.*?</script>)");

    // Ad container divs, matched by a class token in the opening tag. They nest as
    // pub-container > pub-space > sapoAds, so they are peeled innermost first, which keeps each
    // non-greedy match on its own closing tag. dummyPub is a separate placeholder sibling.
    private static final Pattern[] AD_CONTAINERS = {
            divByClass("sapoAds"),
            divByClass("pub-space"),
            divByClass("pub-container"),
            divByClass("dummyPub"),
    };

    private static final Pattern ADSBYGOOGLE =
            Pattern.compile("(?is)<ins[^>]*adsbygoogle[^>]*>.*?</ins>");

    private static final Pattern SCRIPT_SRC =
            Pattern.compile("(?is)\\bsrc\\s*=\\s*([\"'])(.*?)\\1");

    private ArticleHtml() {
    }

    public static String sanitize(String html) {
        if (html == null || html.isEmpty()) {
            return html;
        }
        String out = stripScripts(html);
        for (Pattern container : AD_CONTAINERS) {
            out = container.matcher(out).replaceAll("");
        }
        out = ADSBYGOOGLE.matcher(out).replaceAll("");
        return out;
    }

    private static Pattern divByClass(String token) {
        return Pattern.compile(
                "(?is)<div\\b[^>]*\\bclass\\s*=\\s*[\"'][^\"']*\\b"
                        + Pattern.quote(token)
                        + "\\b[^\"']*[\"'][^>]*>.*?</div>");
    }

    // Removes every script element except those that load an allowed editorial embed by host.
    // Inline scripts have no src and carry ad or tracking configuration, so they are removed.
    private static String stripScripts(String html) {
        Matcher matcher = SCRIPT.matcher(html);
        StringBuffer result = new StringBuffer(html.length());
        while (matcher.find()) {
            String element = matcher.group();
            String replacement = isAllowedEmbed(element) ? Matcher.quoteReplacement(element) : "";
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static boolean isAllowedEmbed(String element) {
        Matcher matcher = SCRIPT_SRC.matcher(element);
        if (!matcher.find()) {
            return false;
        }
        String source = matcher.group(2).trim();
        if (source.startsWith("//")) {
            source = "https:" + source;
        }
        String host;
        try {
            host = new URI(source).getHost();
        } catch (URISyntaxException ignored) {
            return false;
        }
        if (host == null) {
            return false;
        }
        host = host.toLowerCase(Locale.ROOT);
        return isHost(host, "twitter.com")
                || isHost(host, "x.com")
                || isHost(host, "dailymotion.com");
    }

    private static boolean isHost(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }
}
