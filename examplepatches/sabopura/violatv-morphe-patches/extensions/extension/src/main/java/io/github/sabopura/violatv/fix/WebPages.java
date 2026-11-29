package io.github.sabopura.violatv.fix;

import android.net.Uri;
import android.net.http.SslError;
import android.webkit.WebView;

import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature B4. Twitch's in-app web pages (Create Clip, Report, Sign up) are closed with "There was an
 * error" on any certificate error, even one from a request to another site, as an ad blocker or VPN
 * that filters HTTPS causes. While the switch is on, an error from another site is not handed to the
 * page; the request itself stays cancelled, and an error on the page's own site still closes it.
 */
public final class WebPages {
    private static final int FEATURE = Features.FIX_WEB_PAGE_ERRORS;

    private WebPages() {
    }

    /** Hook (ReplaceCalls of the page listener's certificate error, in each web page client). */
    public static void sslError(Object listener, WebView view, SslError error) {
        boolean keep = false;
        try {
            keep = Settings.enabled(FEATURE) && !Guard.failed(FEATURE) && error != null
                    && !sameSite(view == null ? null : view.getUrl(), error.getUrl());
        } catch (Throwable failure) {
            Guard.failed(FEATURE, failure);
        }
        if (!keep) close(listener, view, error);
    }

    /**
     * Whether [failed] is on the site of [page]: the same last two labels of the host, as
     * clips.twitch.tv and www.twitch.tv are. An unknown page or address counts as the same site.
     */
    static boolean sameSite(String page, String failed) {
        String a = site(page), b = site(failed);
        return a == null || b == null || a.equals(b);
    }

    private static String site(String url) {
        if (url == null) return null;
        String host = Uri.parse(url).getHost();
        if (host == null || host.isEmpty()) return null;
        String[] labels = host.toLowerCase(Locale.ROOT).split("\\.");
        return labels.length < 2 ? host : labels[labels.length - 2] + "." + labels[labels.length - 1];
    }

    /** A bridge: the patch fills this with the page listener's handling of a certificate error. */
    static void close(Object listener, WebView view, SslError error) {
    }
}
