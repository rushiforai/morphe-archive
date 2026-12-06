package app.hoitruyenchu.extension.itruyenchu.patches.sync;

import java.io.IOException;

import app.hoitruyenchu.extension.itruyenchu.patches.shared.ContentQuota;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Counts the app's chapter downloads ({@code GET /chapters/{slug}/content/{n}}) in {@link ContentQuota}
 * and notices when the server refuses them. Only looks at a copy of the answer: the request and the
 * answer the app gets are never changed.
 */
final class ContentQuotaInterceptor implements Interceptor {
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Response response = chain.proceed(request);
        try {
            if ("GET".equals(request.method()) && ContentQuota.isContentPath(request.url().encodedPath())) {
                int code = response.code();
                String body = code >= 200 && code < 300 ? response.peekBody(ContentQuota.PEEK_BYTES).string() : null;
                ContentQuota.onResponse(code, body);
            }
        } catch (Throwable ignored) {
            // Never break the app's request.
        }
        return response;
    }
}
