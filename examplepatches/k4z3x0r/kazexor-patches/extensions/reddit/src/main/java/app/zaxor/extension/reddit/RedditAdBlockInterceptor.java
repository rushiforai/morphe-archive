// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditAdBlockInterceptor.java
// Java / Android API 26+ / OkHttp Interceptor rewritten at patch time for Reddit's obfuscated Okio
// Portions derived from jkennethcarino/adobo (GPL-3.0).

package app.zaxor.extension.reddit;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.List;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;

@SuppressWarnings("unused")
public final class RedditAdBlockInterceptor implements Interceptor {

    private static volatile RedditAdBlockInterceptor instance;

    private RedditAdBlockInterceptor() {
    }

    public static RedditAdBlockInterceptor getInstance() {
        if (instance == null) {
            synchronized (RedditAdBlockInterceptor.class) {
                if (instance == null) instance = new RedditAdBlockInterceptor();
            }
        }
        return instance;
    }

    public void inject(List<Interceptor> interceptors) {
        if (interceptors != null && !interceptors.contains(this)) {
            interceptors.add(this);
        }
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String host = request.url().host();
        String apolloOp = request.header(RedditAdBlocker.apolloOperationHeaderName());

        if (RedditAdBlocker.isHostOrOperationBlocked(host, apolloOp)) {
            throw new ConnectException("Blocked by Reddit X0R: " + host);
        }

        Response response = chain.proceed(request);
        if (!RedditSettings.isFeatureActive(RedditPatchFeature.REMOVE_ADS_TELEMETRY)) {
            return response;
        }

        ResponseBody responseBody = response.body();
        MediaType contentType = responseBody != null ? responseBody.contentType() : null;
        if (contentType == null || !"json".equalsIgnoreCase(contentType.subtype())) {
            return response;
        }

        BufferedSource source = responseBody.source();
        source.request(Long.MAX_VALUE);
        Buffer buffer = source.getBuffer().clone();

        Charset charset;
        try {
            charset = contentType.charset(StandardCharsets.UTF_8);
        } catch (UnsupportedCharsetException e) {
            return response;
        }

        String responseBodyJson = buffer.readString(charset);
        String modifiedBodyString = RedditAdBlocker.removeAds(responseBodyJson);
        ResponseBody body = ResponseBody.create(contentType, modifiedBodyString);

        return response.newBuilder()
                .body(body)
                .build();
    }
}
