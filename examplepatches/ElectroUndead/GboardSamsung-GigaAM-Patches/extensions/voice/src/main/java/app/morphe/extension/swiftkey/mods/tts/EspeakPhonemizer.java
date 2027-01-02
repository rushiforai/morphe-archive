package app.morphe.extension.swiftkey.mods.tts;

import android.util.Log;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Native JNI wrapper around {@code libespeak_jni.so} (compiled from csukuangfj/espeak-ng),
 * kept in its native-bound package name so the prebuilt ARM64 shared library links directly.
 */
public final class EspeakPhonemizer {
    private static final String TAG = "GboardEspeak";
    private static final AtomicBoolean loadAttempted = new AtomicBoolean(false);
    private static volatile boolean loaded = false;

    private EspeakPhonemizer() {}

    public static boolean ensureLoaded() {
        if (loaded) return true;
        if (loadAttempted.compareAndSet(false, true)) {
            try {
                System.loadLibrary("espeak_jni");
                loaded = true;
            } catch (Throwable t) {
                Log.e(TAG, "Failed to load libespeak_jni.so", t);
                loaded = false;
            }
        }
        return loaded;
    }

    public static int[][] phonemizeToCodepoints(String dataDir, String voice, String text) {
        if (dataDir == null || dataDir.isEmpty() || text == null || text.trim().isEmpty()) {
            return null;
        }
        if (!ensureLoaded()) return null;
        String v = (voice != null && !voice.trim().isEmpty()) ? voice.trim() : "en-us";
        String[] rawSentences = nativePhonemize(dataDir, v, text);
        return sentencesToNfdCodepoints(rawSentences);
    }

    public static int[][] sentencesToNfdCodepoints(String[] rawSentences) {
        if (rawSentences == null || rawSentences.length == 0) return null;
        List<int[]> out = new ArrayList<>(rawSentences.length);
        for (String s : rawSentences) {
            if (s == null) continue;
            String trimmed = s.trim();
            if (trimmed.isEmpty()) continue;
            String nfd = Normalizer.normalize(trimmed, Normalizer.Form.NFD);
            int cpCount = nfd.codePointCount(0, nfd.length());
            if (cpCount == 0) continue;
            int[] cps = new int[cpCount];
            int idx = 0;
            for (int i = 0; i < nfd.length(); ) {
                int cp = nfd.codePointAt(i);
                cps[idx++] = cp;
                i += Character.charCount(cp);
            }
            out.add(cps);
        }
        return out.isEmpty() ? null : out.toArray(new int[0][]);
    }

    private static native String[] nativePhonemize(String dataDir, String voice, String text);
}
