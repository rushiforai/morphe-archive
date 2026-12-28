// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.OpenClProbe.java
package app.morphe.extension.pixelcamera;

import android.util.Log;

import java.io.BufferedReader;
import java.io.FileReader;

/**
 * Diagnostica: prova a caricare OpenCL dentro la fotocamera e scrive nel log il motivo esatto se fallisce.
 * Se il caricamento riesce, la libreria resta caricata e HDR+ può trovarla.
 * Nel log cercare il tag "EuthopiarOpenCL".
 */
@SuppressWarnings("unused")
public final class OpenClProbe {
    private OpenClProbe() {}

    private static final String TAG = "EuthopiarOpenCL";
    private static boolean done;

    public static synchronized void probe() {
        if (done) return;
        done = true;
        Log.e(TAG, "public.libraries.txt contiene libOpenCL.so: " + listed());
        tryLoad("System.loadLibrary(\"OpenCL\")", () -> System.loadLibrary("OpenCL"));
        tryLoad("System.load(/vendor/lib64/libOpenCL.so)", () -> System.load("/vendor/lib64/libOpenCL.so"));
        tryLoad("System.load(/vendor/lib64/libOpenCL_adreno.so)", () -> System.load("/vendor/lib64/libOpenCL_adreno.so"));
    }

    private static void tryLoad(String what, Runnable load) {
        try {
            load.run();
            Log.e(TAG, what + ": OK");
        } catch (Throwable t) {
            Log.e(TAG, what + ": FALLITO -> " + t);
        }
    }

    private static String listed() {
        try (BufferedReader r = new BufferedReader(new FileReader("/vendor/etc/public.libraries.txt"))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().startsWith("libOpenCL.so")) return "si";
            }
            return "no";
        } catch (Throwable t) {
            return "illeggibile (" + t + ")";
        }
    }
}
