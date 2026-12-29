package hooman.morphe.extension.swiftkey.gigaam;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * JNI bridge to Telegram's TinyASR native library (libtinyasr_jni.so, GPL-3.0,
 * built from github.com/dkaraush/tinyasr).
 */
public final class TinyAsrNative {
    public static volatile int loadState;

    private TinyAsrNative() {}

    public static boolean ensureLoaded() {
        int state = loadState;
        if (state != 0) return state > 0;
        synchronized (TinyAsrNative.class) {
            if (loadState == 0) {
                try {
                    System.loadLibrary("tinyasr_jni");
                    loadState = 1;
                } catch (Throwable ignored) {
                    loadState = -1;
                }
            }
            return loadState > 0;
        }
    }

    public static native int nativeVersion();
    public static native String nativeLastError();
    public static native long nativeLoad(String asrPath, String vadPath, int threads);
    public static native void nativeFree(long modelsHandle);
    public static native String nativeLangs(long modelsHandle);
    public static native String nativeTranscribeBatch(long modelsHandle, String lang, float[] pcm, int beam);
    public static native long nativeSessionNew(long modelsHandle, String lang, int beam, int lowCpu);
    public static native String nativeSessionPush(long sessionHandle, float[] pcm);
    public static native String nativeSessionFinish(long sessionHandle);
    public static native void nativeSessionFree(long sessionHandle);

    /** Parsed result of a JSON event array from {@link #nativeSessionPush} or {@link #nativeSessionFinish}. */
    public static final class SessionUpdate {
        public static final SessionUpdate EMPTY = new SessionUpdate("", false, "", false);
        public final String committedText;
        public final boolean hasPartial;
        public final String partialText;
        public final boolean hasEou;

        public SessionUpdate(String committedText, boolean hasPartial, String partialText, boolean hasEou) {
            this.committedText = committedText == null ? "" : committedText;
            this.hasPartial = hasPartial;
            this.partialText = partialText == null ? "" : partialText;
            this.hasEou = hasEou;
        }
    }

    /**
     * Parses the JSON event array returned by {@link #nativeSessionPush} or {@link #nativeSessionFinish}.
     * Events: {@code commit} (finalized words), {@code replace} (full-context replacement),
     * {@code partial} ({@code open} + {@code tail} unfinalized words), and {@code eou} (end-of-turn).
     */
    public static SessionUpdate parseSessionEvents(String json) {
        if (json == null || json.trim().isEmpty()) return SessionUpdate.EMPTY;
        try {
            JSONArray events = new JSONArray(json);
            StringBuilder committed = new StringBuilder();
            boolean hasPartial = false;
            String partial = "";
            boolean hasEou = false;
            for (int i = 0; i < events.length(); i++) {
                JSONObject ev = events.optJSONObject(i);
                if (ev == null) continue;
                String type = ev.optString("type", "");
                if ("commit".equals(type) || "replace".equals(type)) {
                    if ("replace".equals(type)) committed.setLength(0);
                    appendWords(committed, ev.optJSONArray("words"));
                    // Finalizing words clears any previous unfinalized partial unless a newer partial follows
                    hasPartial = true;
                    partial = "";
                } else if ("partial".equals(type)) {
                    StringBuilder pb = new StringBuilder();
                    appendWords(pb, ev.optJSONArray("open"));
                    appendWords(pb, ev.optJSONArray("tail"));
                    hasPartial = true;
                    partial = pb.toString().trim();
                } else if ("eou".equals(type)) {
                    if (ev.optDouble("p", 0.0) > 0.5) {
                        hasEou = true;
                    }
                }
            }
            return new SessionUpdate(committed.toString().trim(), hasPartial, partial, hasEou);
        } catch (Throwable ignored) {
            return SessionUpdate.EMPTY;
        }
    }

    /**
     * Parses the JSON array of word-arrays returned by {@link #nativeTranscribeBatch} into clean text.
     * Example input: {@code [[{"text":"Привет,","start":0.1,"end":0.4},{"text":"мир!","start":0.4,"end":0.8}]]}
     */
    public static String extractBatchText(String json) {
        if (json == null || json.trim().isEmpty()) return "";
        try {
            JSONArray outer = new JSONArray(json);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < outer.length(); i++) {
                Object elem = outer.opt(i);
                if (elem instanceof JSONArray) {
                    appendWords(sb, (JSONArray) elem);
                } else if (elem instanceof JSONObject) {
                    appendWordObj(sb, (JSONObject) elem);
                }
            }
            return sb.toString().trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * Picks the best supported single language code for {@code requestedLang} from the model's
     * comma-separated language list returned by {@link #nativeLangs}.
     */
    public static String pickSupportedLang(String modelLangsCsv, String requestedLang) {
        if (modelLangsCsv == null || modelLangsCsv.trim().isEmpty()) {
            return (requestedLang == null || requestedLang.trim().isEmpty()) ? "ru" : requestedLang.trim();
        }
        String[] parts = modelLangsCsv.split(",");
        String first = "";
        String req = requestedLang == null ? "" : requestedLang.trim().toLowerCase(java.util.Locale.ROOT);
        for (String p : parts) {
            String code = p.trim();
            if (code.isEmpty()) continue;
            if (first.isEmpty()) first = code;
            if (code.equalsIgnoreCase(req)) return code;
        }
        if (!req.isEmpty()) {
            int dash = req.indexOf('-');
            String base = dash > 0 ? req.substring(0, dash) : req;
            for (String p : parts) {
                String code = p.trim();
                if (code.isEmpty()) continue;
                String lower = code.toLowerCase(java.util.Locale.ROOT);
                if (lower.equals(base) || lower.startsWith(base + "-")) return code;
            }
        }
        return first.isEmpty() ? "ru" : first;
    }

    private static void appendWords(StringBuilder sb, JSONArray words) {
        if (words == null) return;
        for (int j = 0; j < words.length(); j++) {
            JSONObject w = words.optJSONObject(j);
            if (w != null) appendWordObj(sb, w);
        }
    }

    private static void appendWordObj(StringBuilder sb, JSONObject w) {
        String text = w.optString("text", "");
        if (text.isEmpty()) return;
        boolean join = w.optBoolean("join", false);
        if (sb.length() > 0 && !join && !text.startsWith("\n")
                && sb.charAt(sb.length() - 1) != '\n'
                && sb.charAt(sb.length() - 1) != ' ') {
            sb.append(' ');
        }
        sb.append(text);
    }
}
