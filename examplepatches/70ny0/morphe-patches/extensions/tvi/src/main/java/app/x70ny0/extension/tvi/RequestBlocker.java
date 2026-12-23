package app.x70ny0.extension.tvi;

import android.webkit.WebResourceResponse;
import java.io.ByteArrayInputStream;
import java.util.Locale;

/** Answers WebView requests to ad and tracking hosts with an empty response. */
@SuppressWarnings("unused")
public final class RequestBlocker {
    private static final String[] BLOCKED_HOSTS = {
        "jwpltx.com",
        "doubleclick.net",
        "google-analytics.com",
        "googletagmanager.com",
        "consentmanager.net",
        "radiantmediatechs.com",
        "titaniclog.iol.pt",
    };

    private RequestBlocker() {}

    /** An empty response when the URL is on a blocked host, else null. */
    public static WebResourceResponse responseFor(String url) {
        if (url == null) return null;
        String lower = url.toLowerCase(Locale.ROOT);
        for (String host : BLOCKED_HOSTS) {
            if (lower.contains(host)) {
                return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
            }
        }
        return null;
    }
}
