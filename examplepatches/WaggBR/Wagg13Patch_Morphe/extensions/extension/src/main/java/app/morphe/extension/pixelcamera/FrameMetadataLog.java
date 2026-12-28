// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.FrameMetadataLog.java
package app.morphe.extension.pixelcamera;

import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Diagnostica dell'esposizione: scrive nel log (tag "EuthopiarFrame") i dati di esposizione che HDR+
 * riceve per ogni fotogramma (tempo, guadagni, sensore). Al massimo una riga ogni 500 ms per non
 * intasare il log, più tutte quelle dei fotogrammi dello scatto.
 */
@SuppressWarnings("unused")
public final class FrameMetadataLog {
    private FrameMetadataLog() {}

    private static final String TAG = "EuthopiarFrame";
    private static final String[] FLOATS = {
            "actual_exposure_time_ms", "actual_analog_gain", "applied_digital_gain", "post_raw_digital_gain",
    };
    private static final String[] INTS = {"sensor_id", "control_mode"};
    private static final String[] POINTERS = {"ae", "ae_results", "awb", "wb", "clut_data"};

    private static Class<?> jni;
    private static Method pointerOf;
    private static long lastLog;
    private static boolean broken;

    public static void log(Object frameMetadata) {
        if (frameMetadata == null || broken) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastLog < 500) return;
        lastLog = now;
        try {
            if (jni == null) {
                jni = Class.forName("com.google.googlex.gcam.GcamModuleJNI", false,
                        frameMetadata.getClass().getClassLoader());
                for (Method m : frameMetadata.getClass().getDeclaredMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if (Modifier.isStatic(m.getModifiers()) && m.getReturnType() == long.class
                            && p.length == 1 && p[0] == frameMetadata.getClass()) {
                        pointerOf = m;
                        break;
                    }
                }
                if (pointerOf == null) throw new IllegalStateException("puntatore FrameMetadata non trovato");
                pointerOf.setAccessible(true);
            }
            long ptr = (long) pointerOf.invoke(null, frameMetadata);
            StringBuilder sb = new StringBuilder();
            for (String f : FLOATS) sb.append(f).append('=').append(get(f, ptr, frameMetadata)).append(' ');
            for (String f : INTS) sb.append(f).append('=').append(get(f, ptr, frameMetadata)).append(' ');
            for (String f : POINTERS) {
                Object v = get(f, ptr, frameMetadata);
                sb.append(f).append(v instanceof Long && (Long) v != 0L ? "=ok " : "=vuoto ");
            }
            Log.e(TAG, sb.toString().trim());
        } catch (Throwable t) {
            broken = true;
            Log.e(TAG, "diagnostica non disponibile: " + t);
        }
    }

    private static Object get(String field, long ptr, Object fm) {
        try {
            Method m = jni.getMethod("FrameMetadata_" + field + "_get", long.class, fm.getClass());
            return m.invoke(null, ptr, fm);
        } catch (Throwable t) {
            return "?";
        }
    }
}
