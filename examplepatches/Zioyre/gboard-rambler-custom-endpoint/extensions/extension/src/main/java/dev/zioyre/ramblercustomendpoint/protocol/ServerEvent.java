package dev.zioyre.ramblercustomendpoint.protocol;

import org.json.JSONObject;

/** Parsed Protocol v1 server → client frame. Unknown types parse to {@link Type#UNKNOWN}. */
public final class ServerEvent {
    public enum Type { READY, PARTIAL, PROCESSING, FINAL, ERROR, UNKNOWN }

    public final Type type;
    public final String sessionId;
    public final String mode;
    public final String stage;
    public final String text;
    public final String delta;
    public final boolean stable;
    public final String rawTranscript;
    public final String errorCode;
    public final String errorMessage;
    public final boolean retryable;

    private ServerEvent(Type type, String sessionId, String mode, String stage, String text,
            String delta, boolean stable, String rawTranscript, String errorCode,
            String errorMessage, boolean retryable) {
        this.type = type;
        this.sessionId = sessionId;
        this.mode = mode;
        this.stage = stage;
        this.text = text;
        this.delta = delta;
        this.stable = stable;
        this.rawTranscript = rawTranscript;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.retryable = retryable;
    }

    public static ServerEvent parse(String json) {
        try {
            JSONObject o = new JSONObject(json);
            String t = o.optString("type", "");
            Type type;
            switch (t) {
                case "ready":
                    type = Type.READY;
                    break;
                case "partial":
                    type = Type.PARTIAL;
                    break;
                case "processing":
                    type = Type.PROCESSING;
                    break;
                case "final":
                    type = Type.FINAL;
                    break;
                case "error":
                    type = Type.ERROR;
                    break;
                default:
                    type = Type.UNKNOWN;
            }
            return new ServerEvent(type,
                    opt(o, "session_id"),
                    opt(o, "mode"),
                    opt(o, "stage"),
                    opt(o, "text"),
                    opt(o, "delta"),
                    o.optBoolean("is_stable", false),
                    opt(o, "raw_transcript"),
                    opt(o, "code"),
                    opt(o, "message"),
                    o.optBoolean("retryable", false));
        } catch (Exception e) {
            return new ServerEvent(Type.UNKNOWN, null, null, null, null, null, false, null,
                    "invalid_json", e.getMessage(), false);
        }
    }

    private static String opt(JSONObject o, String key) {
        return o.has(key) && !o.isNull(key) ? o.optString(key, null) : null;
    }
}
