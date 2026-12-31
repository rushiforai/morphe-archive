package app.ayham.extension.music.automix;

import android.content.Context;
import android.util.Log;

import app.ayham.extension.music.natives.MelSpectrogram;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.FloatBuffer;
import java.util.Collections;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

/**
 * The analysis' two models (the extension's too): Beat This! (beats and downbeats) and FireRedVAD
 * (where a voice speaks or sings, SingingModel). They ship in the APK's assets (automix/) and are copied to the
 * app's files on first use, where ONNX Runtime opens them.
 */
public final class Models {
    private static final String TAG = Automix.TAG;
    static final String BEAT = "beat_this_final0_q8.onnx";
    static final String VOCALS = "fireredvad_aed.onnx";

    private static OrtSession beat, vocals;
    private static boolean nativeLoaded;

    private Models() {
    }

    /** Closes both models: open, they hold their memory. The next analysis opens them again. */
    static synchronized void release() {
        OrtSession b = beat, v = vocals;
        beat = null;
        vocals = null;
        for (OrtSession s : new OrtSession[]{b, v}) {
            if (s == null) continue;
            try {
                s.close();
            } catch (Throwable t) {
                Log.w(TAG, "a model did not close", t);
            }
        }
    }

    /** The native resampler (the analysis' and the decks'), for other packages. */
    public static float[] resample(float[] x, int from, int to) {
        loadNative();
        return app.ayham.extension.music.natives.MelSpectrogram.nativeResample(x, from, to);
    }

    /**
     * ONNX Runtime's official builds report their use to Microsoft unless this is set before the
     * library loads. When it can't be set, the engine isn't loaded.
     */
    private static void reportingOff() {
        try {
            android.system.Os.setenv("ORT_DISABLE_TELEMETRY", "1", true);
        } catch (android.system.ErrnoException e) {
            throw new IllegalStateException("ONNX Runtime's usage reporting could not be switched off", e);
        }
    }

    /** ONNX Runtime, with its usage reporting off. */
    static OrtEnvironment ort() {
        reportingOff();
        return OrtEnvironment.getEnvironment();
    }

    static synchronized void loadNative() {
        if (nativeLoaded) return;
        reportingOff();
        System.loadLibrary("automix_analysis");
        System.loadLibrary("automix_loopmix");
        nativeLoaded = true;
    }

    /** The model file, copied out of the assets once. */
    private static File file(Context ctx, String name) throws Exception {
        File dir = new File(ctx.getFilesDir(), "automix/models");
        File f = new File(dir, name);
        if (f.length() > 0) return f;
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        // a model an older version of the app used
        File[] had = dir.listFiles();
        if (had != null) for (File old : had) if (!old.getName().equals(BEAT) && !old.getName().equals(VOCALS)) //noinspection ResultOfMethodCallIgnored
            old.delete();
        File tmp = new File(dir, name + ".part");
        try (InputStream in = ctx.getAssets().open("automix/" + name); OutputStream out = new FileOutputStream(tmp)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
        if (!tmp.renameTo(f)) throw new IllegalStateException("could not place " + f);
        Log.i(TAG, "model " + name + " copied from the APK (" + f.length() + " bytes)");
        return f;
    }

    private static OrtSession open(Context ctx, String name) throws Exception {
        // (the session keeps its own copy of the options: the native struct is freed here)
        try (OrtSession.SessionOptions o = new OrtSession.SessionOptions()) {
            return ort().createSession(file(ctx, name).getPath(), o);
        }
    }

    /** Beat This! over mono PCM (any rate); the grid in song seconds from [offsetSec], or null. */
    static synchronized Analysis.BeatSide beats(Context ctx, float[] pcm, int rate, double offsetSec) throws Exception {
        double melRate = MelSpectrogram.nativeSampleRate();
        int mels = MelSpectrogram.nativeMelCount();
        float[] spec = MelSpectrogram.nativeCompute(MelSpectrogram.nativeResample(pcm, rate, melRate), melRate);
        int frames = spec.length / mels;
        if (frames <= 0) return null;
        OrtEnvironment env = ort();
        if (beat == null) beat = open(ctx, BEAT);
        float[] beatLogits = new float[frames], downLogits = new float[frames];
        final int chunk = 1500, border = 6, stride = chunk - 2 * border;
        String input = beat.getInputNames().iterator().next();
        for (int start = 0; start < frames; start += stride) {
            int length = Math.min(chunk, frames - start);
            if (length <= 2 * border && start > 0) break;
            float[] values = new float[length * mels];
            System.arraycopy(spec, start * mels, values, 0, values.length);
            try (OnnxTensor tensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(values), new long[]{1, length, mels});
                 OrtSession.Result result = beat.run(Collections.singletonMap(input, tensor))) {
                float[] b = ((float[][]) result.get(0).getValue())[0];
                float[] d = ((float[][]) result.get(1).getValue())[0];
                int keepFrom = start == 0 ? 0 : border;
                int keepTo = start + length >= frames ? length : length - border;
                for (int i = keepFrom; i < keepTo && start + i < frames; i++) {
                    beatLogits[start + i] = b[i];
                    downLogits[start + i] = d[i];
                }
            }
            if (start + length >= frames) break;
        }
        return BeatGrid.trackBeats(beatLogits, downLogits, offsetSec);
    }

    /** The vocal curve (0-1, sung from 0.25) of a stereo window VOCAL_WINDOW_SEC long, or null. */
    static synchronized Analysis.VocalWindow vocals(Context ctx, float[] left, float[] right, int rate, double startSec) {
        try {
            float[] mono = new float[Math.min(left.length, right.length)];
            for (int i = 0; i < mono.length; i++) mono[i] = (left[i] + right[i]) / 2;
            float[] features = SingingModel.features(rate == SingingModel.RATE ? mono : MelSpectrogram.nativeResample(mono, rate, SingingModel.RATE));
            if (features.length == 0) return null;
            if (vocals == null) vocals = open(ctx, VOCALS);
            Analysis.VocalWindow w = new Analysis.VocalWindow();
            w.startSec = startSec;
            w.fps = SingingModel.FPS;
            w.curve = SingingModel.curve(SingingModel.run(ort(), vocals, features));
            return w;
        } catch (Throwable t) {
            Log.w(TAG, "vocal model failed", t);
            return null;
        }
    }
}
