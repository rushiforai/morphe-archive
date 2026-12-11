package app.xfilter.extension;

import android.util.Log;

import java.io.IOException;
import java.util.List;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Filters GraphQL responses in NewX (12.48.1), which has no Jackson: Apollo sends its requests
 * through OkHttp, whose public API keeps its names. Kept apart from PostFilter so 12.19.1 never
 * loads OkHttp types.
 */
@SuppressWarnings("unused")
public final class ResponseFilter implements Interceptor {
    private static final String GRAPHQL_PATH = "/graphql/";

    /** Called at the start of OkHttpClient(Builder). Outermost, so it sees the decoded body. */
    public static void install(OkHttpClient.Builder builder) {
        try {
            List<Interceptor> interceptors = builder.interceptors();
            // newBuilder() copies the interceptors of an existing client, this one included.
            for (Interceptor i : interceptors) if (i instanceof ResponseFilter) return;
            interceptors.add(0, new ResponseFilter());
        } catch (Throwable t) {
            Log.e(PostFilter.TAG, "install failed", t);
        }
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Response response = chain.proceed(chain.request());
        // X's request composer builds https://api.x.com/graphql/<id>/<operation name>.
        String path = chain.request().url().encodedPath();
        ResponseBody body = response.body();
        MediaType type = body == null ? null : body.contentType();
        if (!path.startsWith(GRAPHQL_PATH) || type == null || !type.toString().contains("json")) return response;

        byte[] in = body.bytes();
        byte[] out = PostFilter.filter(in, PostFilter.scopeOf(path.substring(path.lastIndexOf('/') + 1)));
        return response.newBuilder()
                .removeHeader("Content-Length")
                .body(ResponseBody.create(out, type))
                .build();
    }
}
