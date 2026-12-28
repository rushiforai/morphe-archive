// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.WhiteBalance.java
package app.morphe.extension.pixelcamera;

import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Bilanciamento del bianco del telefono: HDR+ con il tuning generico calcola un bilanciamento troppo
 * caldo. Qui teniamo l'ultimo bilanciamento calcolato dal driver OnePlus (guadagni + matrice colore,
 * già convertiti dall'app in AwbInfo) e lo imponiamo a ogni scatto HDR+ con ShotParams.force_wb.
 */
@SuppressWarnings("unused")
public final class WhiteBalance {
    private WhiteBalance() {}

    private static final String TAG = "EuthopiarWB";
    private static final Object LOCK = new Object();

    private static Class<?> jni;
    private static Object latest; // copia di proprietà nostra
    private static boolean broken;

    /** Chiamato con l'AwbInfo appena creato dai risultati del driver: ne teniamo una copia. */
    public static void remember(Object awbInfo) {
        if (awbInfo == null || broken) return;
        try {
            synchronized (LOCK) {
                Class<?> awbClass = awbInfo.getClass();
                init(awbClass);
                long ptr = pointer(awbInfo);
                long copy = (long) jni.getMethod("new_AwbInfo__SWIG_1", long.class, awbClass)
                        .invoke(null, ptr, awbInfo);
                Constructor<?> ctor = awbClass.getDeclaredConstructor(long.class, boolean.class);
                ctor.setAccessible(true);
                Object old = latest;
                latest = ctor.newInstance(copy, true);
                neutralize(latest);
                if (old != null) {
                    jni.getMethod("delete_AwbInfo", long.class).invoke(null, pointer(old));
                    markReleased(old);
                }
            }
        } catch (Throwable t) {
            broken = true;
            Log.e(TAG, "bilanciamento del bianco non disponibile: " + t);
        }
    }

    /** Chiamato subito prima di Gcam_StartShotCapture con i ShotParams dello scatto. */
    public static void apply(Object shotParams) {
        SfIsp.prepareShot(shotParams);
        if (shotParams == null || broken || !SfSettings.bool(SfSettings.WB_FORCE, true)) return;
        try {
            synchronized (LOCK) {
                if (latest == null) return;
                jni.getMethod("ShotParams_force_wb_set", long.class, shotParams.getClass(), long.class, latest.getClass())
                        .invoke(null, pointer(shotParams), shotParams, pointer(latest), latest);
            }
        } catch (Throwable t) {
            broken = true;
            Log.e(TAG, "impossibile forzare il bilanciamento del bianco: " + t);
        }
    }

    /** Forza della correzione verso il neutro, 0-100. La patch sostituisce il valore con quello scelto. */
    static int defaultStrength() {
        return 60;
    }

    /**
     * Il bilanciamento del driver lascia le foto calde (giallo-arancio) rispetto alla fotocamera OnePlus,
     * che corregge ancora dopo il driver. Qui spostiamo i guadagni verso il neutro: più blu, un po' meno rosso.
     * Scala dimezzata dopo i test della 1.45.0: con 100 = blu +40% una parete bianca a luce calda diventava azzurra già a 60
     * (B/G 1,12) e blu a 100 (B/G 1,24). Ora 100 = blu +20%, rosso -5%; 60 dà circa B/G 1,04 sulla stessa scena.
     */
    private static void neutralize(Object awbInfo) throws Exception {
        float s = Math.max(0, Math.min(100, SfSettings.integer(SfSettings.WB_NEUTRAL, defaultStrength()))) / 100f;
        boolean swap = SfSettings.bool(SfSettings.WB_SWAP_RB, false);
        if (s == 0f && !swap) return;
        Class<?> awbClass = awbInfo.getClass();
        long gainsPtr = (long) jni.getMethod("AwbInfo_rggb_gains_get", long.class, awbClass)
                .invoke(null, pointer(awbInfo), awbInfo);
        if (gainsPtr == 0) return;
        Class<?> fa4 = Class.forName("com.google.googlex.gcam.FloatArray4", false, awbClass.getClassLoader());
        Constructor<?> c = fa4.getDeclaredConstructor(long.class, boolean.class);
        c.setAccessible(true);
        Object gains = c.newInstance(gainsPtr, false);
        Method get = jni.getMethod("FloatArray4_get", long.class, fa4, int.class);
        Method set = jni.getMethod("FloatArray4_set", long.class, fa4, int.class, float.class);
        float r = (float) get.invoke(null, gainsPtr, gains, 0);
        float b = (float) get.invoke(null, gainsPtr, gains, 3);
        if (r <= 0f || b <= 0f) return;
        if (swap) {
            float t = r;
            r = b;
            b = t;
            android.util.Log.i("EuthopiarWB", "guadagni rosso e blu scambiati");
        }
        set.invoke(null, gainsPtr, gains, 0, r * (1f - 0.05f * s));
        set.invoke(null, gainsPtr, gains, 3, b * (1f + 0.20f * s));
    }

    private static void init(Class<?> anyGcamClass) throws ClassNotFoundException {
        if (jni == null) {
            jni = Class.forName("com.google.googlex.gcam.GcamModuleJNI", false, anyGcamClass.getClassLoader());
        }
    }

    /** Ogni classe SWIG ha un metodo statico (Classe) -> long che restituisce il puntatore nativo. */
    static long pointer(Object swigObject) throws Exception {
        for (Method m : swigObject.getClass().getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (Modifier.isStatic(m.getModifiers()) && m.getReturnType() == long.class
                    && p.length == 1 && p[0] == swigObject.getClass()) {
                m.setAccessible(true);
                return (long) m.invoke(null, swigObject);
            }
        }
        // Alcune classi SWIG (es. ShotParams) non hanno getCPtr: il puntatore è nel campo long "a".
        for (Class<?> c = swigObject.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == long.class) {
                    f.setAccessible(true);
                    return f.getLong(swigObject);
                }
            }
        }
        throw new IllegalStateException("puntatore non trovato per " + swigObject.getClass().getName());
    }

    /** Dopo delete_AwbInfo l'oggetto Java non deve liberare di nuovo la memoria: azzeriamo i campi. */
    private static void markReleased(Object swigObject) {
        for (java.lang.reflect.Field f : swigObject.getClass().getDeclaredFields()) {
            try {
                f.setAccessible(true);
                if (f.getType() == long.class) f.setLong(swigObject, 0L);
                else if (f.getType() == boolean.class) f.setBoolean(swigObject, false);
            } catch (Throwable ignored) {
            }
        }
    }
}
