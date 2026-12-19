package app.dabrogost.extension.twitch.proxy;

import java.io.IOException;

/**
 * Network-level OkHttp interceptor placed AFTER Twitch's auth & integrity interceptors so
 * {@code Authorization} can be stripped cleanly without removing {@code Client-ID},
 * {@code Client-Integrity}, {@code Client-Session-Id}, or device headers.
 *
 * <p>At patch time, this class is mutated to implement Twitch's obfuscated OkHttp {@code Interceptor}
 * interface with an {@code intercept(Chain)} method delegating to {@link #interceptImpl(Object)}.
 */
public final class MorpheAuthStripNetworkInterceptor {
    public static final MorpheAuthStripNetworkInterceptor INSTANCE =
            new MorpheAuthStripNetworkInterceptor();

    private MorpheAuthStripNetworkInterceptor() {
    }

    public Object interceptImpl(Object chain) throws IOException {
        Object req = OkHttpBridge.chainRequest(chain);
        String marker = OkHttpBridge.getRequestHeader(req, GqlPlaybackProcessor.MARKER_STRIP_AUTH);
        if ("1".equals(marker)) {
            req = OkHttpBridge.rebuildRequest(
                    req,
                    null,
                    null,
                    true,
                    false,
                    true,
                    false
            );
        }
        return OkHttpBridge.chainProceed(chain, req);
    }
}
