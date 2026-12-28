// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.AiRunner.java
package app.morphe.extension.pixelcamera;

import android.content.Context;
import android.system.Os;
import android.util.Log;

import com.google.ai.edge.litert.Accelerator;
import com.google.ai.edge.litert.CompiledModel;
import com.google.ai.edge.litert.Environment;
import com.google.ai.edge.litert.TensorBuffer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Esegue un modello AI con LiteRT 2.x provando, nell'ordine:
 *  1. NPU Hexagon (Qualcomm QNN), usando le librerie QNN già presenti nel telefono (copiate nella cartella privata
 *     dell'app, perché l'app non può caricarle dalle cartelle di sistema);
 *  2. GPU Adreno;
 *  3. CPU.
 * Se un acceleratore non si avvia, si passa al successivo senza errori per l'utente.
 */
final class AiRunner {
    private static final String TAG = "EuthopiarAI";

    /** Preferenza: 0 = NPU, 1 = GPU, 2 = CPU. La patch sostituisce il valore. */
    static int defaultPreferred() {
        return 0;
    }

    /** Librerie QNN del telefono: dove cercarle (prima cartella che le ha tutte). */
    private static final String[][] QNN_SETS = {
            {"/odm/lib64", "/odm/lib/rfsa/adsp"},
            {"/system_ext/lib64", "/odm/lib/rfsa/adsp"},
            {"/vendor/lib64", "/vendor/lib/rfsa/adsp"},
    };
    private static final String[] QNN_HOST_LIBS = {
            "libQnnSystem.so", "libQnnHtpV81Stub.so", "libQnnHtp.so", "libQnnHtpPrepare.so"};
    private static final String QNN_SKEL = "libQnnHtpV81Skel.so";
    private static final String[] LITERT_NPU_LIBS = {
            "libLiteRtDispatch_Qualcomm.so", "libLiteRtCompilerPlugin_Qualcomm.so"};

    private static Environment npuEnv;
    private static Environment plainEnv;
    private static boolean npuBroken;

    private final CompiledModel model;
    private final List<TensorBuffer> inputs;
    private final List<TensorBuffer> outputs;
    final String accelerator;

    private AiRunner(CompiledModel model, String accelerator) throws Exception {
        this.model = model;
        this.accelerator = accelerator;
        this.inputs = model.createInputBuffers();
        this.outputs = model.createOutputBuffers();
    }

    float[] run(float[] input) throws Exception {
        inputs.get(0).writeFloat(input);
        model.run(inputs, outputs);
        return outputs.get(0).readFloat();
    }

    /** Crea il modello sul miglior acceleratore disponibile. */
    static AiRunner create(Context context, String asset) throws Exception {
        int pref = SfSettings.integer(SfSettings.AI_ACCELERATOR, defaultPreferred());
        Throwable last = null;
        if (pref <= 0 && !npuBroken) {
            try {
                Environment env = npuEnvironment(context);
                CompiledModel m = CompiledModel.Companion.create(context.getAssets(), asset,
                        new CompiledModel.Options(Accelerator.NPU).disableAutoFallbackToCpu(), env);
                AiRunner r = new AiRunner(m, "NPU");
                Log.i(TAG, "modello " + asset + " sulla NPU Hexagon");
                return r;
            } catch (Throwable t) {
                last = t;
                npuBroken = true; // non riprovare a ogni foto
                Log.e(TAG, "NPU non disponibile, provo la GPU: " + t);
            }
        }
        if (pref <= 1) {
            try {
                CompiledModel m = CompiledModel.Companion.create(context.getAssets(), asset,
                        new CompiledModel.Options(Accelerator.GPU).disableAutoFallbackToCpu(), plainEnvironment());
                AiRunner r = new AiRunner(m, "GPU");
                Log.i(TAG, "modello " + asset + " sulla GPU");
                return r;
            } catch (Throwable t) {
                last = t;
                Log.e(TAG, "GPU non disponibile, uso la CPU: " + t);
            }
        }
        try {
            CompiledModel m = CompiledModel.Companion.create(context.getAssets(), asset,
                    new CompiledModel.Options(Accelerator.CPU), plainEnvironment());
            AiRunner r = new AiRunner(m, "CPU");
            Log.i(TAG, "modello " + asset + " sulla CPU");
            return r;
        } catch (Throwable t) {
            if (last != null) t.addSuppressed(last);
            throw t instanceof Exception ? (Exception) t : new RuntimeException(t);
        }
    }

    private static synchronized Environment plainEnvironment() throws Exception {
        if (plainEnv == null) plainEnv = Environment.Companion.create(new HashMap<>());
        return plainEnv;
    }

    /**
     * Prepara la cartella privata con le librerie LiteRT per Qualcomm (dall'APK) e quelle QNN del telefono,
     * imposta ADSP_LIBRARY_PATH (da lì la NPU carica la parte che gira sul DSP) e crea l'ambiente LiteRT.
     */
    private static synchronized Environment npuEnvironment(Context context) throws Exception {
        if (npuEnv != null) return npuEnv;
        File dir = new File(context.getFilesDir(), "euthopiar_qnn");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("cartella QNN non creata");

        String[] set = null;
        for (String[] s : QNN_SETS) {
            boolean ok = new File(s[1], QNN_SKEL).canRead();
            for (String lib : QNN_HOST_LIBS) ok &= new File(s[0], lib).canRead();
            if (ok) { set = s; break; }
        }
        if (set == null) throw new IllegalStateException("librerie QNN del telefono non trovate o non leggibili");
        Log.i(TAG, "librerie QNN da " + set[0] + " e " + set[1]);

        for (String lib : QNN_HOST_LIBS) copyIfChanged(new File(set[0], lib), new File(dir, lib));
        copyIfChanged(new File(set[1], QNN_SKEL), new File(dir, QNN_SKEL));
        for (String lib : LITERT_NPU_LIBS) copyAsset(context, "euthopiar/npu/" + lib, new File(dir, lib));

        String adsp = dir.getAbsolutePath() + ";" + set[1] + ";/vendor/lib/rfsa/adsp;/vendor/dsp/cdsp;/vendor/dsp";
        Os.setenv("ADSP_LIBRARY_PATH", adsp, true);

        // Le librerie QNN si cercano a vicenda per nome: caricate prima, il linker le ritrova già in memoria.
        for (String lib : new String[]{"libQnnSystem.so", "libQnnHtpV81Stub.so", "libQnnHtp.so"}) {
            System.load(new File(dir, lib).getAbsolutePath());
        }

        Map<Environment.Option, String> options = new HashMap<>();
        options.put(Environment.Option.DispatchLibraryDir, dir.getAbsolutePath());
        options.put(Environment.Option.CompilerPluginLibraryDir, dir.getAbsolutePath());
        npuEnv = Environment.Companion.create(options);
        return npuEnv;
    }

    private static void copyIfChanged(File src, File dst) throws Exception {
        if (dst.isFile() && dst.length() == src.length() && dst.lastModified() >= src.lastModified()) return;
        try (InputStream in = new FileInputStream(src)) {
            write(in, dst);
        }
    }

    private static void copyAsset(Context context, String asset, File dst) throws Exception {
        try (InputStream in = context.getAssets().open(asset)) {
            write(in, dst);
        }
    }

    private static void write(InputStream in, File dst) throws Exception {
        File tmp = new File(dst.getPath() + ".tmp");
        if (dst.exists()) { dst.setWritable(true); }
        try (OutputStream out = new FileOutputStream(tmp)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
        if (!tmp.renameTo(dst)) throw new IllegalStateException("copia non riuscita: " + dst);
        // Android 14+: il codice caricato dinamicamente deve essere in sola lettura.
        //noinspection ResultOfMethodCallIgnored
        dst.setReadOnly();
    }
}
