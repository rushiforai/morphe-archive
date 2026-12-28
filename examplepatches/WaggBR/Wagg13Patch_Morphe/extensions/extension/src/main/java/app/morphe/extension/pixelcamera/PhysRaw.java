// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.PhysRaw.java
package app.morphe.extension.pixelcamera;

import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.OutputConfiguration;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import android.view.Surface;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * Uscita RAW10 4096x3072 di una camera fisica aggiunta alla sessione dell'app e agganciata alle richieste di scatto
 * quando quell'obiettivo è attivo. Il fotogramma arriva nell'istante dello scatto, senza aspettare HDR+.
 * (RAW10: con RAW_SENSOR il driver non riempie la stream fisica insieme al RAW logico dell'app, provato con JCam.)
 */
final class PhysRaw {
    static final int W = 4096, H = 3072;

    final String id;
    private final String tag;
    private volatile ImageReader reader;
    private volatile Surface surface;
    private HandlerThread thread;
    private final Map<CaptureRequest.Builder, Boolean> seen = Collections.synchronizedMap(new WeakHashMap<>());

    private final Object lock = new Object();
    private byte[] frame;
    private long frameAt;
    /** Rotazione della foto chiesta dall'app nell'ultima richiesta di scatto (gradi). */
    volatile int jpegOrientation = 90;
    /** Ora (uptime) dell'ultima richiesta di scatto con questa uscita. */
    volatile long requestedAt;
    /** Chiamato sul thread del lettore con il fotogramma RAW16 appena copiato. */
    volatile Consumer<byte[]> onFrame;

    /**
     * Toglie dalla richiesta di scatto i RAW logici dell'app. Sull'obiettivo attivo (camera 2 a 1x) il driver blocca
     * la richiesta se ci sono insieme il RAW fisico e quello logico, che sono lo stesso sensore (provato con JCam:
     * solo fisico 149 ms, fisico + logico nessun risultato). Con la tele invece convivono.
     */
    final boolean removeLogicalRaw;
    /** Superfici RAW delle uscite dell'app (dalla configurazione della sessione). */
    static final java.util.Set<Surface> APP_RAW = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));

    PhysRaw(String id, String tag, boolean removeLogicalRaw) {
        this.id = id;
        this.tag = tag;
        this.removeLogicalRaw = removeLogicalRaw;
    }

    /** Ricorda le superfici RAW delle uscite dell'app. */
    static void scanOutputs(java.util.List<?> outs) {
        APP_RAW.clear();
        for (Object o : outs) {
            if (!(o instanceof OutputConfiguration)) continue;
            try {
                OutputConfiguration oc = (OutputConfiguration) o;
                java.lang.reflect.Field f = OutputConfiguration.class.getDeclaredField("mConfiguredFormat");
                f.setAccessible(true);
                int fmt = f.getInt(oc);
                if (fmt == android.graphics.ImageFormat.RAW_SENSOR || fmt == android.graphics.ImageFormat.RAW10
                        || fmt == android.graphics.ImageFormat.RAW12 || fmt == android.graphics.ImageFormat.RAW_PRIVATE) {
                    for (Surface s : oc.getSurfaces()) if (s != null) APP_RAW.add(s);
                }
            } catch (Throwable t) {
                Log.w("EuthopiarFast", "formato dell'uscita non letto: " + t);
            }
        }
        Log.i("EuthopiarFast", "uscite RAW dell'app: " + APP_RAW.size());
    }

    private void removeRawTargets(CaptureRequest.Builder b) {
        int n = 0;
        synchronized (APP_RAW) {
            for (Surface s : APP_RAW) {
                b.removeTarget(s);
                n++;
            }
        }
        Log.i(tag, "RAW logici tolti dalla richiesta di scatto: " + n);
    }

    PhysRaw(String id, String tag) {
        this(id, tag, false);
    }


    /** L'uscita è nella sessione corrente. */
    boolean configured() {
        Surface s = surface;
        return s != null && s.isValid();
    }

    OutputConfiguration output() {
        Surface s = surface();
        if (s == null) return null;
        OutputConfiguration oc = new OutputConfiguration(s);
        oc.setPhysicalCameraId(id);
        return oc;
    }

    private synchronized Surface surface() {
        if (surface != null && surface.isValid()) return surface;
        if (thread == null) {
            thread = new HandlerThread(tag);
            thread.start();
        }
        ImageReader r = ImageReader.newInstance(W, H, android.graphics.ImageFormat.RAW10, 2);
        r.setOnImageAvailableListener(this::onImage, new Handler(thread.getLooper()));
        reader = r;
        surface = r.getSurface();
        return surface;
    }

    /** Aggancia l'uscita a una richiesta di scatto, se l'obiettivo attivo è questo. */
    boolean onBuilder(CaptureRequest.Builder b) {
        if (b == null || !configured() || seen.containsKey(b)) return false;
        seen.put(b, Boolean.TRUE);
        Integer intent = b.get(CaptureRequest.CONTROL_CAPTURE_INTENT);
        if (intent == null || intent != CaptureRequest.CONTROL_CAPTURE_INTENT_STILL_CAPTURE) return false;
        String active = LogicalCamera.lastActive();
        if (!id.equals(active)) return false;
        b.addTarget(surface);
        if (removeLogicalRaw) removeRawTargets(b);
        try {
            Integer o = b.get(CaptureRequest.JPEG_ORIENTATION);
            jpegOrientation = o == null ? 90 : o;
        } catch (Throwable ignored) {
            jpegOrientation = 90;
        }
        requestedAt = SystemClock.uptimeMillis();
        Log.i(tag, "uscita RAW della camera " + id + " aggiunta alla richiesta di scatto");
        return true;
    }

    private void onImage(ImageReader r) {
        Image i = null;
        try {
            i = r.acquireLatestImage();
            if (i != null) copy(i);
        } catch (Throwable t) {
            Log.w(tag, "fotogramma della camera " + id + " non letto: " + t);
        } finally {
            if (i != null) i.close();
        }
    }

    private void copy(Image i) {
        try {
            Image.Plane p = i.getPlanes()[0];
            ByteBuffer b = p.getBuffer();
            int stride = p.getRowStride();
            byte[] out = new byte[W * H * 2];
            byte[] row = new byte[W * 5 / 4];
            // RAW10 MIPI: 4 pixel in 5 byte (4 byte con gli 8 bit alti, poi un byte con i 2 bit bassi di ognuno).
            for (int y = 0; y < H; y++) {
                b.position(y * stride);
                b.get(row);
                int o = y * W * 2;
                for (int x = 0, k = 0; x < W; x += 4, k += 5) {
                    int lo = row[k + 4] & 0xff;
                    for (int j = 0; j < 4; j++) {
                        int v = ((row[k + j] & 0xff) << 2) | ((lo >> (2 * j)) & 3);
                        out[o + (x + j) * 2] = (byte) v;
                        out[o + (x + j) * 2 + 1] = (byte) (v >> 8);
                    }
                }
            }
            synchronized (lock) {
                frame = out;
                frameAt = SystemClock.uptimeMillis();
            }
            Log.i(tag, "fotogramma RAW della camera " + id + " ricevuto ("
                    + (SystemClock.uptimeMillis() - requestedAt) + " ms dopo la richiesta)");
            Consumer<byte[]> c = onFrame;
            if (c != null) c.accept(out);
        } catch (Throwable t) {
            Log.w(tag, "fotogramma della camera " + id + " non copiato: " + t);
        }
    }

    /** L'ultimo fotogramma se arrivato negli ultimi maxAgeMs (poi viene consumato). */
    byte[] take(long maxAgeMs) {
        ImageReader r = reader;
        boolean have;
        synchronized (lock) {
            have = frame != null;
        }
        if (!have && r != null) {
            Image i = null;
            try {
                i = r.acquireLatestImage();
                if (i != null) copy(i);
            } catch (Throwable t) {
                Log.w(tag, "lettura diretta non riuscita: " + t);
            } finally {
                if (i != null) i.close();
            }
        }
        synchronized (lock) {
            byte[] f = frame;
            if (f == null || SystemClock.uptimeMillis() - frameAt > maxAgeMs) return null;
            frame = null;
            return f;
        }
    }

    void drop() {
        synchronized (lock) {
            frame = null;
        }
    }
}
