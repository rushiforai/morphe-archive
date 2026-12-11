package dev.zioyre.ramblercustomendpoint.net;

import android.util.Base64;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * HTTP utilities for endpoint communication.
 */
public final class HttpUtils {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final int DEFAULT_TIMEOUT = 30000;

    private static volatile OkHttpClient sClient;

    private HttpUtils() {}

    private static @NonNull OkHttpClient getClient(int timeoutMs) {
        if (sClient == null) {
            synchronized (HttpUtils.class) {
                if (sClient == null) {
                    sClient = new OkHttpClient.Builder()
                        .connectTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                        .readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                        .writeTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                        .build();
                }
            }
        }
        return sClient;
    }

    public static void postJson(@NonNull String url,
                                 @NonNull String json,
                                 @Nullable Map<String, String> headers,
                                 int timeoutMs,
                                 @NonNull Callback callback) {
        RequestBody body = RequestBody.create(json, JSON);
        Request.Builder builder = new Request.Builder().url(url).post(body);
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                builder.addHeader(entry.getKey(), entry.getValue());
            }
        }
        getClient(timeoutMs).newCall(builder.build()).enqueue(callback);
    }

    public static @Nullable String postJsonSync(@NonNull String url,
                                                 @NonNull String json,
                                                 @Nullable Map<String, String> headers,
                                                 int timeoutMs) throws IOException {
        RequestBody body = RequestBody.create(json, JSON);
        Request.Builder builder = new Request.Builder().url(url).post(body);
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                builder.addHeader(entry.getKey(), entry.getValue());
            }
        }
        try (Response response = getClient(timeoutMs).newCall(builder.build()).execute()) {
            if (response.body() != null) {
                return response.body().string();
            }
            return null;
        }
    }

    public static @NonNull String encodeBasicAuth(@NonNull String username, @NonNull String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.encodeToString(credentials.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
    }

    public static @NonNull String encodeBearerToken(@NonNull String token) {
        return "Bearer " + token;
    }
}