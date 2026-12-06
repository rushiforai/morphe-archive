/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.preview;

import android.util.Log;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.HttpUrl;

public final class WebpagePreviewInterceptor implements Interceptor {
    private static final int MAX_HTML_BYTES = 256 * 1024;
    private static final OkHttpClient FALLBACK_CLIENT = new OkHttpClient();

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new WebpagePreviewInterceptor());
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl proxy = request.url();
        if (!"ap.syncforreddit.com".equals(proxy.host()) || !"/image".equals(proxy.encodedPath())
                || !"GET".equals(request.method())) return chain.proceed(request);
        String target = proxy.queryParameter("url");
        HttpUrl page = target == null ? null : HttpUrl.parse(target);
        if (page == null || !"https".equals(page.scheme())) return chain.proceed(request);

        Response original = chain.proceed(request);
        if (original.code() != 401 && original.code() != 404 && original.code() != 410)
            return original;
        try {
            Request.Builder pageRequest = new Request.Builder().url(page);
            String userAgent = original.request().header("User-Agent");
            if (userAgent != null) pageRequest.header("User-Agent", userAgent);
            try (Response html = FALLBACK_CLIENT.newCall(pageRequest.build()).execute()) {
                ResponseBody body = html.body();
                MediaType type = body == null ? null : body.contentType();
                if (!html.isSuccessful() || type == null || !"text".equals(type.type())
                        || !"html".equals(type.subtype())) {
                    Log.i("MixSync", "Webpage preview page unavailable for " + page.host()
                            + " HTTP " + html.code() + " type=" + type);
                    return original;
                }
                InputStreamReader reader = new InputStreamReader(
                        body.byteStream(), StandardCharsets.UTF_8);
                StringBuilder head = new StringBuilder();
                char[] chunk = new char[8192];
                int read;
                while (head.length() < MAX_HTML_BYTES && (read = reader.read(chunk, 0,
                        Math.min(chunk.length, MAX_HTML_BYTES - head.length()))) != -1)
                    head.append(chunk, 0, read);
                Element image = Jsoup.parse(head.toString(), html.request().url().toString())
                        .select("meta[property=og:image], meta[name=twitter:image]").first();
                if (image == null) {
                    Log.i("MixSync", "Webpage preview page has no image metadata for " + page.host());
                    return original;
                }
                HttpUrl imageUrl = HttpUrl.parse(image.absUrl("content"));
                if (imageUrl == null || !"https".equals(imageUrl.scheme())) {
                    Log.i("MixSync", "Webpage preview image URL invalid for " + page.host());
                    return original;
                }
                Request.Builder imageRequest = new Request.Builder().url(imageUrl);
                if (userAgent != null) imageRequest.header("User-Agent", userAgent);
                Response result = FALLBACK_CLIENT.newCall(imageRequest.build()).execute();
                ResponseBody imageBody = result.body();
                MediaType imageType = imageBody == null ? null : imageBody.contentType();
                if (result.isSuccessful() && imageType != null && "image".equals(imageType.type())) {
                    Log.i("MixSync", "Recovered webpage preview from " + page.host());
                    original.close();
                    return result;
                }
                Log.w("MixSync", "Webpage preview image failed for " + page.host()
                        + " HTTP " + result.code() + " type=" + imageType);
                result.close();
            }
        } catch (IOException | RuntimeException e) {
            Log.w("MixSync", "Webpage preview fallback failed for " + page.host(), e);
        }
        return original;
    }
}
