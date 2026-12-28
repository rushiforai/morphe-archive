package app.x70ny0.extension.observador;

import android.util.Log;
import java.io.IOException;
import java.util.Locale;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Drops first and third party analytics requests that the React Native OkHttp client makes. Hosts
 * are matched by parsed host, not by substring. A blocked request never leaves the device and is
 * answered locally with an empty body, so the calling code sees an ordinary success and the app
 * keeps working. Every other request passes through. GrowthBook feature evaluation is left in
 * place because it drives app behaviour, its analytics egress goes to the Observador event host
 * that this interceptor already blocks.
 */
@SuppressWarnings("unused")
public final class Telemetry {
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private Telemetry() {}

    private static boolean isBlocked(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.ROOT);
        if (h.equals("events.observador.pt")) return true;
        if (h.equals("sentry.io") || h.endsWith(".sentry.io")) return true;
        if (h.endsWith(".chartbeat.com") || h.endsWith(".chartbeat.net")) return true;
        if (h.equals("gemius.pl") || h.endsWith(".gemius.pl")) return true;
        return false;
    }

    /**
     * Wraps the React Native OkHttp client with the blocking interceptor. Returns the original
     * client if wrapping fails, so the app keeps working.
     */
    public static OkHttpClient wrap(OkHttpClient client) {
        try {
            return client.newBuilder().addInterceptor(new BlockInterceptor()).build();
        } catch (Throwable t) {
            Log.e("x70ny0", "telemetry wrap failed", t);
            return client;
        }
    }

    private static final class BlockInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            try {
                if (isBlocked(request.url().host())) {
                    return new Response.Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(ResponseBody.create("{}", JSON))
                        .build();
                }
            } catch (Throwable t) {
                Log.e("x70ny0", "telemetry block failed", t);
            }
            return chain.proceed(request);
        }
    }
}
