package dev.zioyre.ramblercustomendpoint;

import android.util.Base64;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;

/**
 * WebSocket client for real-time streaming transcription.
 */
public final class WebSocketClient {
    private static final String TAG = "WebSocketClient";

    private final String mWsUrl;
    private final String mToken;
    private final String mLanguage;
    private final HttpClient mHttpClient;
    private final ExecutorService mExecutor;
    private volatile WebSocket mWebSocket;
    private final AtomicBoolean mConnected = new AtomicBoolean(false);
    private volatile RamblerCustomEndpoint.TranscriptionCallback mCallback;

    public WebSocketClient(@NonNull String baseUrl, @NonNull String token, @NonNull String language) {
        String wsUrl = baseUrl.replace("http://", "ws://").replace("https://", "wss://");
        mWsUrl = wsUrl.endsWith("/") ? wsUrl + "v1/ws" : wsUrl + "/v1/ws";
        mToken = token;
        mLanguage = language;
        mHttpClient = HttpClient.newBuilder().build();
        mExecutor = Executors.newSingleThreadExecutor();
    }

    public boolean isOpen() {
        return mConnected.get() && mWebSocket != null;
    }

    public void sendAudio(@NonNull RamblerCustomEndpoint.AudioChunk audio,
                          @NonNull RamblerCustomEndpoint.TranscriptionCallback callback) {
        mCallback = callback;
        if (!mConnected.get()) {
            connect();
        }
        if (mWebSocket != null && mConnected.get()) {
            JSONObject json = new JSONObject();
            json.put("audio", Base64.encodeToString(audio.data, Base64.NO_WRAP));
            json.put("sample_rate", audio.sampleRate);
            json.put("channels", audio.channelCount);
            json.put("language", mLanguage);
            mWebSocket.sendText(json.toString(), true);
        } else {
            callback.onError(new IOException("WebSocket not connected"));
        }
    }

    private void connect() {
        mHttpClient.newWebSocketBuilder()
            .buildAsync(URI.create(mWsUrl), new WebSocket.Listener() {
                @Override
                public void onOpen(WebSocket webSocket) {
                    mWebSocket = webSocket;
                    mConnected.set(true);
                    // Send auth
                    JSONObject auth = new JSONObject();
                    auth.put("type", "auth");
                    auth.put("token", mToken);
                    webSocket.sendText(auth.toString(), true);
                    webSocket.request(1);
                }

                @Override
                public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                    try {
                        JSONObject msg = new JSONObject(data.toString());
                        String type = msg.optString("type", "");
                        if ("transcription".equals(type)) {
                            String text = msg.optString("text", "");
                            boolean isFinal = msg.optBoolean("is_final", false);
                            if (mCallback != null) {
                                mCallback.onResult(text, isFinal);
                            }
                        } else if ("error".equals(type)) {
                            String error = msg.optString("message", "Unknown error");
                            if (mCallback != null) {
                                mCallback.onError(new IOException(error));
                            }
                        }
                    } catch (Exception e) {
                        Log.w(TAG, "WS message parse error", e);
                    }
                    webSocket.request(1);
                    return CompletableFuture.completedFuture(null);
                }

                @Override
                public void onError(WebSocket webSocket, Throwable error) {
                    mConnected.set(false);
                    if (mCallback != null) {
                        mCallback.onError(error);
                    }
                }

                @Override
                public void onClose(WebSocket webSocket, int statusCode, String reason) {
                    mConnected.set(false);
                    mWebSocket = null;
                }
            }, mExecutor);
    }

    public void close() {
        if (mWebSocket != null) {
            mWebSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Client shutdown").join();
        }
        mExecutor.shutdown();
    }
}