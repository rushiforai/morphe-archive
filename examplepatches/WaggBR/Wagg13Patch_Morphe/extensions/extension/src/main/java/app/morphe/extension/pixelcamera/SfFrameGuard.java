// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfFrameGuard.java
package app.morphe.extension.pixelcamera;

import android.util.Log;

import java.lang.reflect.Method;
import java.nio.ByteBuffer;

/**
 * Protezione per il modulo Google che valuta i fotogrammi (BurstCurator, thread "frame-qual"). Sulla tele del
 * OnePlus 15 a volte riceve un fotogramma con il piano colore (UV) vuoto: Halide si ferma con
 * "Input buffer src_uv is accessed at 0, which is beyond the max (-1)" e l'app va in crash. Qui i fotogrammi non
 * validi vengono saltati (risultato vuoto) invece di arrivare al codice nativo.
 */
public final class SfFrameGuard {
    private SfFrameGuard() {}

    private static final String TAG = "EuthopiarFrame";
    private static final byte[] EMPTY = new byte[0];
    private static volatile Method plain, policy;
    private static volatile int skipped;

    private static boolean valid(ByteBuffer y, int i, int i2, ByteBuffer u, int i3, int i4, ByteBuffer v,
                                 int i5, int i6, int i7, int i8) {
        boolean ok = y != null && u != null && v != null && y.capacity() > 0 && u.capacity() > 0 && v.capacity() > 0
                && i > 0 && i2 > 0 && i3 > 0 && i4 > 0 && i5 > 0 && i6 > 0 && i7 > 1 && i8 > 1;
        if (!ok && skipped++ < 20) {
            Log.w(TAG, "fotogramma saltato: y=" + cap(y) + " " + i + "," + i2 + " u=" + cap(u) + " " + i3 + "," + i4
                    + " v=" + cap(v) + " " + i5 + "," + i6 + " size " + i7 + "x" + i8);
        }
        return ok;
    }

    private static String cap(ByteBuffer b) {
        return b == null ? "null" : String.valueOf(b.capacity());
    }

    public static byte[] processYUV(Object curator, long handle, ByteBuffer y, int i, int i2, ByteBuffer u, int i3,
                                    int i4, ByteBuffer v, int i5, int i6, int i7, int i8, byte[] meta, int i9) {
        if (!valid(y, i, i2, u, i3, i4, v, i5, i6, i7, i8)) return EMPTY;
        try {
            Method m = plain;
            if (m == null) {
                m = curator.getClass().getMethod("nativeProcessYUV", long.class, ByteBuffer.class, int.class, int.class,
                        ByteBuffer.class, int.class, int.class, ByteBuffer.class, int.class, int.class, int.class,
                        int.class, byte[].class, int.class);
                plain = m;
            }
            return (byte[]) m.invoke(curator, handle, y, i, i2, u, i3, i4, v, i5, i6, i7, i8, meta, i9);
        } catch (Throwable t) {
            Log.w(TAG, "valutazione fotogramma non riuscita: " + t);
            return EMPTY;
        }
    }

    public static byte[] processYUVWithPolicy(Object curator, long handle, ByteBuffer y, int i, int i2, ByteBuffer u,
                                              int i3, int i4, ByteBuffer v, int i5, int i6, int i7, int i8,
                                              byte[] meta, int i9, byte[] pol) {
        if (!valid(y, i, i2, u, i3, i4, v, i5, i6, i7, i8)) return EMPTY;
        try {
            Method m = policy;
            if (m == null) {
                m = curator.getClass().getMethod("nativeProcessYUVWithPolicy", long.class, ByteBuffer.class, int.class,
                        int.class, ByteBuffer.class, int.class, int.class, ByteBuffer.class, int.class, int.class,
                        int.class, int.class, byte[].class, int.class, byte[].class);
                policy = m;
            }
            return (byte[]) m.invoke(curator, handle, y, i, i2, u, i3, i4, v, i5, i6, i7, i8, meta, i9, pol);
        } catch (Throwable t) {
            Log.w(TAG, "valutazione fotogramma non riuscita: " + t);
            return EMPTY;
        }
    }
}
