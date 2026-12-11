package dev.zioyre.ramblercustomendpoint.session;

import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import dev.zioyre.ramblercustomendpoint.RamblerCustomEndpoint;
import java.util.UUID;

/**
 * Session management for continuous transcription.
 */
public final class TranscriptionSession {
    private static final String TAG = "TranscriptionSession";

    private final String mSessionId;
    private final RamblerCustomEndpoint mEndpoint;
    private volatile boolean mActive;
    private volatile boolean mPaused;
    private String mAccumulatedText = "";
    private long mStartTime;
    private long mLastActivityTime;
    private SessionListener mListener;

    public interface SessionListener {
        void onSessionStart(@NonNull String sessionId);
        void onPartialResult(@NonNull String text);
        void onFinalResult(@NonNull String text);
        void onSessionEnd(@NonNull String sessionId, @NonNull String fullText);
        void onError(@NonNull Exception e);
    }

    public TranscriptionSession(@NonNull RamblerCustomEndpoint endpoint) {
        mSessionId = UUID.randomUUID().toString();
        mEndpoint = endpoint;
    }

    public void start(@Nullable SessionListener listener) {
        mListener = listener;
        mActive = true;
        mPaused = false;
        mAccumulatedText = "";
        mStartTime = System.currentTimeMillis();
        mLastActivityTime = mStartTime;
        if (mListener != null) {
            mListener.onSessionStart(mSessionId);
        }
    }

    public void feedAudio(@NonNull RamblerCustomEndpoint.AudioChunk chunk) {
        if (!mActive || mPaused) return;
        mLastActivityTime = System.currentTimeMillis();
        mEndpoint.transcribe(chunk, new RamblerCustomEndpoint.TranscriptionCallback() {
            @Override
            public void onResult(@NonNull String text, boolean isFinal) {
                if (isEmpty(text)) return;
                if (isFinal) {
                    mAccumulatedText = TextProcessor.joinWithSpace(mAccumulatedText, text);
                    if (mListener != null) {
                        mListener.onFinalResult(text);
                    }
                } else {
                    String partial = TextProcessor.joinWithSpace(mAccumulatedText, text);
                    if (mListener != null) {
                        mListener.onPartialResult(partial);
                    }
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                if (mListener != null) {
                    mListener.onError(e);
                }
            }
        });
    }

    public void pause() {
        mPaused = true;
    }

    public void resume() {
        mPaused = false;
    }

    public void stop() {
        if (!mActive) return;
        mActive = false;
        if (mListener != null) {
            mListener.onSessionEnd(mSessionId, mAccumulatedText);
        }
    }

    public @NonNull String getSessionId() {
        return mSessionId;
    }

    public @NonNull String getAccumulatedText() {
        return mAccumulatedText;
    }

    public long getDurationMs() {
        return System.currentTimeMillis() - mStartTime;
    }

    public boolean isActive() {
        return mActive;
    }

    public boolean isPaused() {
        return mPaused;
    }

    private static boolean isEmpty(@Nullable String s) {
        return s == null || s.trim().isEmpty();
    }
}