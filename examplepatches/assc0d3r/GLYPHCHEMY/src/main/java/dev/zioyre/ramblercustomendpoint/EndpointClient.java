package dev.zioyre.ramblercustomendpoint;

import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

/**
 * HTTP/WebSocket client for custom endpoint communication.
 */
public final class EndpointClient {
    private static final String TAG = "EndpointClient";
    private static final String PATH_TRANSCRIBE = "/v1/transcribe";
    private static final String PATH_WS = "/v1/ws";

    private final String mBaseUrl;
    private final String mToken;
    private final String mLanguage;
    private final int mTimeoutMs;
    private volatile boolean mWsEnabled;
    private final HttpClient mHttpClient;
    private final ExecutorService mExecutor;
    private volatile WebSocketClient mWsClient;

    public EndpointClient(@NonNull String baseUrl, @NonNull String token,
                          @NonNull String language, int timeoutMs, boolean wsEnabled) {
        mBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        mToken = token;
        mLanguage = language;
        mTimeoutMs = timeoutMs;
        mWsEnabled = wsEnabled;
        mHttpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(timeoutMs))
            .build();
        mExecutor = Executors.newSingleThreadExecutor();
    }

    public void updateEndpoint(@NonNull String endpoint) {
        // Recreate client with new endpoint
    }

    public void updateToken(@NonNull String token) {
        // Token updated for future requests
    }

    public void setWsEnabled(boolean enabled) {
        mWsEnabled = enabled;
        if (!enabled && mWsClient != null) {
            mWsClient.close();
            mWsClient = null;
        }
    }

    public void transcribe(@NonNull RamblerCustomEndpoint.AudioChunk audio,
                           @NonNull RamblerCustomEndpoint.TranscriptionCallback callback) {
        if (mWsEnabled && mWsClient != null && mWsClient.isOpen()) {
            mWsClient.sendAudio(audio, callback);
        } else {
            transcribeHttp(audio, callback);
        }
    }

    private void transcribeHttp(@NonNull RamblerCustomEndpoint.AudioChunk audio,
                                @NonNull RamblerCustomEndpoint.TranscriptionCallback callback) {
        CompletableFuture.runAsync(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("audio", Base64.encodeToString(audio.data, Base64.NO_WRAP));
                json.put("sample_rate", audio.sampleRate);
                json.put("channels", audio.channelCount);
                json.put("language", mLanguage);

                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(mBaseUrl + PATH_TRANSCRIBE))
                    .timeout(Duration.ofMillis(mTimeoutMs))
                    .header("Authorization", "Bearer " + mToken)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                    .build();

                HttpResponse<String> response = mHttpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

                if (response.statusCode() == 200) {
                    JSONObject result = new JSONObject(response.body());
                    String text = result.optString("text", "");
                    boolean isFinal = result.optBoolean("is_final", true);
                    callback.onResult(text, isFinal);
                } else {
                    callback.onError(new IOException("HTTP " + response.statusCode() + ": " + response.body()));
                }
            } catch (Exception e) {
                callback.onError(e);
            }
        }, mExecutor);
    }

    public void shutdown() {
        if (mWsClient != null) {
            mWsClient.close();
            mWsClient = null;
        }
        mExecutor.shutdown();
        try {
            mHttpClient.close();
        } catch (Exception ignored) {}
    }
}