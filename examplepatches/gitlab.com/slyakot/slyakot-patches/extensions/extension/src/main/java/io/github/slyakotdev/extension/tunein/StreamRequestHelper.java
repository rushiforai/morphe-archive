package io.github.slyakotdev.extension.tunein;

import android.net.Uri;

import java.util.Locale;

/**
 * Runtime helper for the TuneIn "Unlock Premium" patch.
 *
 * Called from ExoPlayer's OkHttpDataSource.open(...) before adding the User-Agent header.
 * Broadcaster SSAI relays (notably AdSwizz AIS on *.leanstream.co, used by Stingray,
 * Rogers, Corus, etc.) stitch audio pre-roll ads directly into the HLS/MP3 stream when
 * they recognize a mobile/media-player User-Agent, even when TuneIn's own ads are disabled.
 * Using a generic non-player User-Agent on those SSAI hosts causes AIS to serve the live
 * broadcast segments immediately without pre-roll ad stitching, while leaving every other
 * host (podcasts, direct station streams, etc.) untouched.
 */
@SuppressWarnings("unused")
public class StreamRequestHelper {

    private static final String SSAI_USER_AGENT = "curl/8.5.0";

    private static final String[] SSAI_HOST_SUFFIXES = {
            "leanstream.co",
            "adswizz.com",
            "cdnstream1.com",
            "streamtheworld.com",
    };

    public static String resolveUserAgent(Uri uri, String defaultUserAgent) {
        if (uri == null) {
            return defaultUserAgent;
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            return defaultUserAgent;
        }
        String lowerHost = host.toLowerCase(Locale.ROOT);
        for (String suffix : SSAI_HOST_SUFFIXES) {
            if (lowerHost.equals(suffix) || lowerHost.endsWith("." + suffix)) {
                return SSAI_USER_AGENT;
            }
        }
        return defaultUserAgent;
    }
}
