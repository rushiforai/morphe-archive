package dev.zioyre.ramblercustomendpoint.protocol;

import androidx.annotation.NonNull;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Protocol message definitions for custom endpoint communication.
 */
public final class Protocol {
    private Protocol() {}

    public static final String TYPE_AUTH = "auth";
    public static final String TYPE_TRANSCRIBE = "transcribe";
    public static final String TYPE_TRANSCRIPTION = "transcription";
    public static final String TYPE_ERROR = "error";
    public static final String TYPE_PING = "ping";
    public static final String TYPE_PONG = "pong";
    public static final String TYPE_CONFIG = "config";

    public static @NonNull JSONObject createAuth(@NonNull String token) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("type", TYPE_AUTH);
            obj.put("token", token);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return obj;
    }

    public static @NonNull JSONObject createTranscribe(@NonNull String audioBase64,
                                                        int sampleRate,
                                                        int channels,
                                                        @NonNull String language) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("type", TYPE_TRANSCRIBE);
            obj.put("audio", audioBase64);
            obj.put("sample_rate", sampleRate);
            obj.put("channels", channels);
            obj.put("language", language);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return obj;
    }

    public static @NonNull JSONObject createConfig(@NonNull String language,
                                                    boolean interimResults,
                                                    boolean punctuation) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("type", TYPE_CONFIG);
            obj.put("language", language);
            obj.put("interim_results", interimResults);
            obj.put("punctuation", punctuation);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return obj;
    }

    public static @NonNull JSONObject createPing() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("type", TYPE_PING);
            obj.put("timestamp", System.currentTimeMillis());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return obj;
    }

    public static class TranscriptionResult {
        public final String text;
        public final boolean isFinal;
        public final float confidence;

        public TranscriptionResult(@NonNull String text, boolean isFinal, float confidence) {
            this.text = text;
            this.isFinal = isFinal;
            this.confidence = confidence;
        }

        public static @Nullable TranscriptionResult fromJson(@NonNull JSONObject json) {
            try {
                if (!TYPE_TRANSCRIPTION.equals(json.optString("type"))) return null;
                String text = json.optString("text", "");
                boolean isFinal = json.optBoolean("is_final", false);
                float confidence = (float) json.optDouble("confidence", 1.0);
                return new TranscriptionResult(text, isFinal, confidence);
            } catch (Exception e) {
                return null;
            }
        }
    }

    public static class ErrorResult {
        public final String message;
        public final int code;

        public ErrorResult(@NonNull String message, int code) {
            this.message = message;
            this.code = code;
        }

        public static @Nullable ErrorResult fromJson(@NonNull JSONObject json) {
            try {
                if (!TYPE_ERROR.equals(json.optString("type"))) return null;
                String message = json.optString("message", "Unknown error");
                int code = json.optInt("code", -1);
                return new ErrorResult(message, code);
            } catch (Exception e) {
                return null;
            }
        }
    }
}