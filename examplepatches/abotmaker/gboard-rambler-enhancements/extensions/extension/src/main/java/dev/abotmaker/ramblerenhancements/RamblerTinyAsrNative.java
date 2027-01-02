package dev.abotmaker.ramblerenhancements;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * JNI bridge for Telegram's TinyASR native library ({@code libtinyasr_jni.so}).
 *
 * <p>The native library is loaded lazily on first use so idle Gboard sessions carry zero native
 * memory overhead when local voice typing is unused.</p>
 */
public final class RamblerTinyAsrNative {
    private static final String LIB_NAME = "tinyasr_jni";

    private static final Object LOAD_LOCK = new Object();
    private static volatile boolean loadAttempted;
    private static volatile boolean libraryLoaded;
    private static volatile String loadError;

    private RamblerTinyAsrNative() {
    }

    public static boolean ensureLoaded() {
        if (loadAttempted) {
            return libraryLoaded;
        }
        synchronized (LOAD_LOCK) {
            if (loadAttempted) {
                return libraryLoaded;
            }
            try {
                System.loadLibrary(LIB_NAME);
                libraryLoaded = true;
                loadError = null;
            } catch (Throwable t) {
                libraryLoaded = false;
                loadError = t.getClass().getSimpleName() + ": " + t.getMessage();
            } finally {
                loadAttempted = true;
            }
            return libraryLoaded;
        }
    }

    public static boolean isLoaded() {
        return libraryLoaded;
    }

    public static String getLoadError() {
        return loadError;
    }

    public static native int nativeVersion();

    public static native int nativePinToBigCores();

    public static native long nativeLoadModels(String asrPath, String vadPath, String[] errOut);

    /**
     * Has long texts divided into paragraphs from the next session or file on, or no longer with a
     * null path. Never call it while one is running.
     */
    public static native boolean nativeSetParagraphs(
            long modelsHandle, String paragraphsPath, String[] errOut);

    public static native void nativeFreeModels(long modelsHandle);

    public static native void nativeSetThreads(long modelsHandle, int threads);

    public static native String[] nativeModelLanguages(long modelsHandle);

    public static native long nativeSessionNew(
            long modelsHandle, String lang, int beam, boolean lowCpu, String[] errOut);

    public static native void nativeSessionSetContext(
            long sessionHandle, String title, String description, String caption, float score);

    public static native String nativeSessionPush(
            long sessionHandle, float[] pcm, int offset, int length);

    public static native String nativeSessionFinish(long sessionHandle);

    public static native void nativeSessionFree(long sessionHandle);

    /** Reads a finished recording as a whole. Faster than a session, and as good. */
    public static native long nativeFileNew(
            long modelsHandle, String lang, int beam, String[] errOut);

    public static native void nativeFileSetContext(long fileHandle, String words, float score);

    public static native void nativeFilePush(long fileHandle, float[] pcm);

    public static native void nativeFileFinish(long fileHandle);

    /** The next words as JSON, or null until more audio is pushed. */
    public static native String nativeFileNext(long fileHandle);

    public static native void nativeFileFree(long fileHandle);

    /**
     * How likely each language is spoken in a recording, judged by up to {@code maxSpeech} samples
     * of speech in it. Null if there are less than {@code minSpeech}, or on a problem.
     */
    public static native float[] nativeLanguageScores(
            String lidPath, String vadPath, float[] pcm, int minSpeech, int maxSpeech,
            String[] languages);

    /**
     * Parses TinyASR JSON event arrays ({@code commit}, {@code replace}, {@code partial}) and
     * updates {@code committedOut}. Returns the latest partial string if a {@code partial} event
     * was present, an empty string if a {@code commit}/{@code replace} cleared the open partial,
     * or {@code null} when no text event was present.
     */
    static String extractEvents(String eventsJson, StringBuilder committedOut) {
        if (eventsJson == null || eventsJson.isEmpty()) {
            return null;
        }
        String latestPartial = null;
        try {
            JSONArray arr = new JSONArray(eventsJson);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject ev = arr.optJSONObject(i);
                if (ev == null) {
                    continue;
                }
                String type = ev.optString("type", "");
                if ("commit".equals(type)) {
                    appendWords(ev.optJSONArray("words"), committedOut);
                    latestPartial = "";
                } else if ("replace".equals(type)) {
                    committedOut.setLength(0);
                    appendWords(ev.optJSONArray("words"), committedOut);
                    latestPartial = "";
                } else if ("partial".equals(type)) {
                    StringBuilder p = new StringBuilder();
                    appendWords(ev.optJSONArray("open"), p);
                    appendWords(ev.optJSONArray("tail"), p);
                    latestPartial = p.toString().trim();
                }
            }
        } catch (Throwable ignored) {
        }
        return latestPartial;
    }

    /** Adds the words of {@link #nativeFileNext}. */
    static void appendFileWords(String wordsJson, StringBuilder out) throws JSONException {
        appendWords(new JSONArray(wordsJson), out);
    }

    private static void appendWords(JSONArray words, StringBuilder out) {
        if (words == null) {
            return;
        }
        for (int i = 0; i < words.length(); i++) {
            JSONObject w = words.optJSONObject(i);
            if (w == null) {
                continue;
            }
            String text = w.optString("text", "");
            if (text.isEmpty()) {
                continue;
            }
            boolean join = w.optBoolean("join", false);
            if (!join && out.length() > 0) {
                char prev = out.charAt(out.length() - 1);
                if (prev != ' ' && prev != '\n') {
                    out.append(' ');
                }
            }
            out.append(text);
        }
    }
}
