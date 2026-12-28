package app.x70ny0.extension.observador;

import android.util.Log;
import java.io.IOException;
import java.util.Locale;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Marks Observador article responses as freely readable. The API already returns the full
 * article body; the app only hides it behind a local overlay driven by article flags and the
 * GrowthBook feature payload. This interceptor edits the article detail response before the
 * JavaScript runtime sees it, so the overlay is not shown. Every other request passes through.
 */
@SuppressWarnings("unused")
public final class ArticleAccess {
    private static final String ARTICLE_PATH = "/wp-json/obs/v5/items/post/";
    private static final String FORCE_FREE_OPTION = "obs_force_no_premium";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private ArticleAccess() {}

    private static boolean isArticle(String url) {
        if (url == null) return false;
        try {
            java.net.URI uri = new java.net.URI(url);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null) return false;
            String h = host.toLowerCase(Locale.ROOT);
            return (h.equals("observador.pt") || h.equals("staging.observador.pt"))
                && path.startsWith("/wp-json/obs/v5/items/post/");
        } catch (Throwable t) {
            return false;
        }
    }

    private static String patchBody(String text) throws Exception {
        JSONObject post = new JSONObject(text);
        post.put("premium", false);
        JSONArray options = post.optJSONArray("options");
        if (options == null) {
            options = new JSONArray();
            post.put("options", options);
        }
        boolean found = false;
        for (int i = 0; i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);
            if (option != null && FORCE_FREE_OPTION.equals(option.optString("name"))) {
                option.put("value", true);
                found = true;
            }
        }
        if (!found) {
            JSONObject option = new JSONObject();
            option.put("name", FORCE_FREE_OPTION);
            option.put("value", true);
            options.put(option);
        }
        return post.toString();
    }

    /**
     * Wraps the React Native OkHttp client with an interceptor that edits article detail
     * responses and lets every other request proceed. Returns the original client if wrapping
     * fails, so the app keeps working.
     */
    public static OkHttpClient wrap(OkHttpClient client) {
        try {
            return client.newBuilder().addInterceptor(new AccessInterceptor()).build();
        } catch (Throwable t) {
            Log.e("x70ny0", "wrap failed", t);
            return client;
        }
    }

    private static final class AccessInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            Response response = chain.proceed(request);
            try {
                if (response.code() != 200 || !isArticle(String.valueOf(request.url()))) {
                    return response;
                }
                ResponseBody body = response.body();
                if (body == null) return response;
                String original = body.string();
                String patched;
                try {
                    patched = patchBody(original);
                } catch (Throwable t) {
                    patched = original;
                }
                try {
                    JSONObject post = new JSONObject(patched);
                    Object id = post.opt("id");
                    if (id != null) LocalSave.rememberArticle(String.valueOf(id), patched);
                } catch (Throwable ignored) {
                }
                return response.newBuilder()
                    .removeHeader("Content-Length")
                    .removeHeader("Content-Encoding")
                    .header("Content-Type", "application/json; charset=utf-8")
                    .body(ResponseBody.create(patched, JSON))
                    .build();
            } catch (Throwable t) {
                Log.e("x70ny0", "article response edit failed", t);
                return response;
            }
        }
    }
}
