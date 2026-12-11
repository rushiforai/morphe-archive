package dev.zioyre.ramblercustomendpoint;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main entry point for the Rambler Custom Endpoint extension.
 * Preserves SecretBox encryption on KEY_TOKEN as specified in v1.1.0.
 */
public final class RamblerCustomEndpoint {
    private static final String TAG = "RamblerCustomEndpoint";
    private static final String PREFS_NAME = "rambler_custom_endpoint_prefs";
    private static final String KEY_ENDPOINT = "endpoint_url";
    private static final String KEY_TOKEN = "auth_token"; // SecretBox encrypted
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_TIMEOUT = "timeout_ms";
    private static final String KEY_WS_ENABLED = "ws_enabled";

    private static volatile RamblerCustomEndpoint sInstance;
    private final Context mContext;
    private final SharedPreferences mPrefs;
    private final ExecutorService mExecutor;
    private volatile EndpointClient mClient;

    private RamblerCustomEndpoint(@NonNull Context context) {
        mContext = context.getApplicationContext();
        mPrefs = mContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        mExecutor = Executors.newSingleThreadExecutor();
    }

    public static @NonNull RamblerCustomEndpoint getInstance(@NonNull Context context) {
        if (sInstance == null) {
            synchronized (RamblerCustomEndpoint.class) {
                if (sInstance == null) {
                    sInstance = new RamblerCustomEndpoint(context);
                }
            }
        }
        return sInstance;
    }

    public boolean isEnabled() {
        return mPrefs.getBoolean(KEY_ENABLED, false);
    }

    public void setEnabled(boolean enabled) {
        mPrefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
        if (enabled && mClient == null) {
            initializeClient();
        } else if (!enabled && mClient != null) {
            mClient.shutdown();
            mClient = null;
        }
    }

    public @Nullable String getEndpoint() {
        return mPrefs.getString(KEY_ENDPOINT, null);
    }

    public void setEndpoint(@NonNull String endpoint) {
        mPrefs.edit().putString(KEY_ENDPOINT, endpoint).apply();
        if (mClient != null) {
            mClient.updateEndpoint(endpoint);
        }
    }

    public @Nullable String getToken() {
        // SecretBox decryption happens here - token is stored encrypted
        String encrypted = mPrefs.getString(KEY_TOKEN, null);
        if (encrypted == null) return null;
        return SecretBox.decrypt(encrypted);
    }

    public void setToken(@NonNull String token) {
        // SecretBox encryption before storage
        String encrypted = SecretBox.encrypt(token);
        mPrefs.edit().putString(KEY_TOKEN, encrypted).apply();
        if (mClient != null) {
            mClient.updateToken(token);
        }
    }

    public @NonNull String getLanguage() {
        return mPrefs.getString(KEY_LANGUAGE, "auto");
    }

    public void setLanguage(@NonNull String language) {
        mPrefs.edit().putString(KEY_LANGUAGE, language).apply();
    }

    public int getTimeoutMs() {
        return mPrefs.getInt(KEY_TIMEOUT, 30000);
    }

    public void setTimeoutMs(int timeoutMs) {
        mPrefs.edit().putInt(KEY_TIMEOUT, timeoutMs).apply();
    }

    public boolean isWsEnabled() {
        return mPrefs.getBoolean(KEY_WS_ENABLED, true);
    }

    public void setWsEnabled(boolean enabled) {
        mPrefs.edit().putBoolean(KEY_WS_ENABLED, enabled).apply();
        if (mClient != null) {
            mClient.setWsEnabled(enabled);
        }
    }

    public void transcribe(@NonNull AudioChunk audio, @NonNull TranscriptionCallback callback) {
        if (mClient == null) {
            initializeClient();
        }
        if (mClient != null) {
            mClient.transcribe(audio, callback);
        } else {
            callback.onError(new IllegalStateException("Client not initialized"));
        }
    }

    private void initializeClient() {
        String endpoint = getEndpoint();
        String token = getToken();
        if (endpoint != null && token != null) {
            mClient = new EndpointClient(endpoint, token, getLanguage(), getTimeoutMs(), isWsEnabled());
        }
    }

    public void shutdown() {
        if (mClient != null) {
            mClient.shutdown();
            mClient = null;
        }
        mExecutor.shutdown();
    }

    public interface TranscriptionCallback {
        void onResult(@NonNull String text, boolean isFinal);
        void onError(@NonNull Exception e);
    }

    public static class AudioChunk {
        public final byte[] data;
        public final int sampleRate;
        public final int channelCount;
        public final long timestampMs;

        public AudioChunk(byte[] data, int sampleRate, int channelCount, long timestampMs) {
            this.data = data;
            this.sampleRate = sampleRate;
            this.channelCount = channelCount;
            this.timestampMs = timestampMs;
        }
    }
}