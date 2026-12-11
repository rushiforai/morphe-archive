package dev.zioyre.ramblercustomendpoint.bridge;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import dev.zioyre.ramblercustomendpoint.RamblerCustomEndpoint;
import dev.zioyre.ramblercustomendpoint.audio.AudioCapture;
import dev.zioyre.ramblercustomendpoint.session.TranscriptionSession;

/**
 * Bridge between Gboard voice typing and custom endpoint.
 * This is the main integration point called from patched smali.
 */
public final class RamblerBridge {
    private static final String TAG = "RamblerBridge";
    private static volatile RamblerBridge sInstance;
    private final Context mContext;
    private final RamblerCustomEndpoint mEndpoint;
    private volatile TranscriptionSession mSession;
    private volatile boolean mInitialized;

    private RamblerBridge(@NonNull Context context) {
        mContext = context.getApplicationContext();
        mEndpoint = RamblerCustomEndpoint.getInstance(mContext);
        mInitialized = true;
    }

    public static @NonNull RamblerBridge getInstance(@NonNull Context context) {
        if (sInstance == null) {
            synchronized (RamblerBridge.class) {
                if (sInstance == null) {
                    sInstance = new RamblerBridge(context);
                }
            }
        }
        return sInstance;
    }

    public boolean isReady() {
        return mInitialized && mEndpoint.isEnabled()
            && mEndpoint.getEndpoint() != null
            && mEndpoint.getToken() != null;
    }

    public void startTranscription(@NonNull TranscriptionSession.SessionListener listener) {
        if (!isReady()) {
            listener.onError(new IllegalStateException("Bridge not ready"));
            return;
        }
        mSession = new TranscriptionSession(mEndpoint);
        mSession.start(listener);
    }

    public void feedAudioData(@NonNull byte[] data, int sampleRate, int channels) {
        if (mSession != null && mSession.isActive()) {
            RamblerCustomEndpoint.AudioChunk chunk = new RamblerCustomEndpoint.AudioChunk(
                data, sampleRate, channels, System.currentTimeMillis());
            mSession.feedAudio(chunk);
        }
    }

    public void pauseTranscription() {
        if (mSession != null) {
            mSession.pause();
        }
    }

    public void resumeTranscription() {
        if (mSession != null) {
            mSession.resume();
        }
    }

    public void stopTranscription() {
        if (mSession != null) {
            mSession.stop();
            mSession = null;
        }
    }

    public @Nullable String getAccumulatedText() {
        return mSession != null ? mSession.getAccumulatedText() : null;
    }

    public void shutdown() {
        stopTranscription();
        mEndpoint.shutdown();
        mInitialized = false;
    }

    // Static methods called from patched smali
    public static boolean isCustomEndpointEnabled(@NonNull Context context) {
        try {
            return getInstance(context).isReady();
        } catch (Exception e) {
            Log.w(TAG, "isCustomEndpointEnabled error", e);
            return false;
        }
    }

    public static void onVoiceInputStart(@NonNull Context context,
                                          @NonNull TranscriptionSession.SessionListener listener) {
        try {
            getInstance(context).startTranscription(listener);
        } catch (Exception e) {
            Log.w(TAG, "onVoiceInputStart error", e);
            listener.onError(e);
        }
    }

    public static void onVoiceInputAudio(@NonNull Context context,
                                          @NonNull byte[] data, int sampleRate, int channels) {
        try {
            getInstance(context).feedAudioData(data, sampleRate, channels);
        } catch (Exception e) {
            Log.w(TAG, "onVoiceInputAudio error", e);
        }
    }

    public static void onVoiceInputEnd(@NonNull Context context) {
        try {
            getInstance(context).stopTranscription();
        } catch (Exception e) {
            Log.w(TAG, "onVoiceInputEnd error", e);
        }
    }
}