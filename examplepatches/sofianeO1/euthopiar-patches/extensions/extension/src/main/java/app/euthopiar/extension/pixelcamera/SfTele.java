package app.euthopiar.extension.pixelcamera;

import android.graphics.Rect;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.params.OutputConfiguration;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import android.view.Surface;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Tele a piena risoluzione. Quando la tele è attiva il driver mette nel RAW della camera logica l'immagine della
 * tele ridotta alle coordinate della principale (circa 1 MP). La fotocamera OnePlus invece chiede uno stream per
 * ogni obiettivo: qui si aggiunge alla sessione un'uscita RAW16 4096x3072 della camera fisica 4, la si aggancia
 * alle richieste di scatto e quel fotogramma (12 MP) va all'ISP al posto del RAW fuso di HDR+.
 *
 * Opzione tele_full (spenta di default finché non è provata).
 */
public final class SfTele {
    private SfTele() {}

    private static final String TAG = "EuthopiarTele";
    static final String PHYS = "4";
    static final int W = 4096, H = 3072;
    /** Rapporto ottico della tele rispetto alla principale (focali 12,19 / 5,59 e sensori diversi). */
    static final float OPTICAL = 3.41f;

    private static volatile ImageReader reader;
    private static volatile Surface surface;
    private static HandlerThread thread;
    private static final Map<CaptureRequest.Builder, Boolean> SEEN = Collections.synchronizedMap(new WeakHashMap<>());

    private static final Object LOCK = new Object();
    private static byte[] frame;
    private static long frameAt;
    private static long frameTs;

    static boolean enabled() {
        return SfSettings.bool(SfSettings.TELE_FULL, false) && SfIsp.enabled();
    }

    /** Uscite della sessione dell'app: con l'opzione accesa si aggiunge la RAW della tele. */
    public static List<?> outputs(List<?> outs) {
        try {
            if (!enabled() || outs == null || outs.isEmpty()) return outs;
            if (!(outs.get(0) instanceof OutputConfiguration)) return outs;
            Surface s = surface();
            if (s == null) return outs;
            OutputConfiguration oc = new OutputConfiguration(s);
            oc.setPhysicalCameraId(PHYS);
            List<Object> l = new ArrayList<>(outs);
            l.add(oc);
            Log.i(TAG, "sessione: aggiunta uscita RAW10 " + W + "x" + H + " della camera fisica " + PHYS
                    + " (" + outs.size() + " -> " + l.size() + " uscite)");
            return l;
        } catch (Throwable t) {
            Log.w(TAG, "uscita della tele non aggiunta: " + t);
            return outs;
        }
    }

    private static synchronized Surface surface() {
        if (surface != null && surface.isValid()) return surface;
        if (thread == null) {
            thread = new HandlerThread("EuthopiarTele");
            thread.start();
        }
        // RAW10: con RAW_SENSOR il driver non riempie la stream fisica insieme al RAW logico dell'app (provato con JCam).
        ImageReader r = ImageReader.newInstance(W, H, android.graphics.ImageFormat.RAW10, 2);
        r.setOnImageAvailableListener(SfTele::onImage, new Handler(thread.getLooper()));
        reader = r;
        surface = r.getSurface();
        return surface;
    }

    /** Chiamato a ogni CaptureRequest.Builder.set dell'app (da SfZoom.set). */
    static void onBuilder(CaptureRequest.Builder b) {
        try {
            if (b == null || surface == null || !enabled() || SEEN.containsKey(b)) return;
            SEEN.put(b, Boolean.TRUE);
            Integer intent = b.get(CaptureRequest.CONTROL_CAPTURE_INTENT);
            String active = LogicalCamera.lastActive();
            if (intent == null || intent != CaptureRequest.CONTROL_CAPTURE_INTENT_STILL_CAPTURE) return;
            Log.i(TAG, "richiesta di scatto (obiettivo attivo " + active + ")");
            if (!PHYS.equals(active)) return;
            b.addTarget(surface);
            Log.i(TAG, "uscita della tele aggiunta alla richiesta di scatto");
        } catch (Throwable t) {
            Log.w(TAG, "richiesta non modificata: " + t);
        }
    }

    private static void onImage(ImageReader r) {
        Log.i(TAG, "fotogramma della tele disponibile");
        Image i = null;
        try {
            i = r.acquireLatestImage();
            if (i == null) {
                Log.w(TAG, "fotogramma della tele: nessuna immagine");
                return;
            }
            copy(i);
        } catch (Throwable t) {
            Log.w(TAG, "fotogramma della tele non letto: " + t);
        } finally {
            if (i != null) i.close();
        }
    }

    private static void copy(Image i) {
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
            synchronized (LOCK) {
                frame = out;
                frameAt = SystemClock.uptimeMillis();
                frameTs = i.getTimestamp();
            }
            Log.i(TAG, "fotogramma della tele a piena risoluzione ricevuto (stride " + stride + ")");
        } catch (Throwable t) {
            Log.w(TAG, "fotogramma della tele non copiato: " + t);
        }
    }

    /** L'ultimo fotogramma della tele se arrivato negli ultimi maxAgeMs (poi viene consumato). */
    static byte[] take(long maxAgeMs) {
        // Se l'avviso del lettore non è arrivato, si prova a prendere l'immagine direttamente.
        ImageReader r = reader;
        boolean have;
        synchronized (LOCK) {
            have = frame != null;
        }
        if (!have && r != null) {
            Image i = null;
            try {
                i = r.acquireLatestImage();
                Log.i(TAG, "lettura diretta del fotogramma della tele: " + (i != null ? "presente" : "assente"));
                if (i != null) copy(i);
            } catch (Throwable t) {
                Log.w(TAG, "lettura diretta non riuscita: " + t);
            } finally {
                if (i != null) i.close();
            }
        }
        synchronized (LOCK) {
            byte[] f = frame;
            if (f == null || SystemClock.uptimeMillis() - frameAt > maxAgeMs) return null;
            frame = null;
            return f;
        }
    }

    /**
     * Ritaglio dello zoom nel sensore della tele: quello del driver se il risultato lo riporta, altrimenti quello
     * centrale da zoom / rapporto ottico.
     */
    static Rect crop(CaptureResult result) {
        try {
            Rect r = result == null ? null : result.get(CaptureResult.LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_SENSOR_CROP_REGION);
            if (r != null && r.width() > 64 && r.height() > 64 && r.right <= W && r.bottom <= H) return r;
            Float z = result == null ? null : result.get(CaptureResult.CONTROL_ZOOM_RATIO);
            Rect c = result == null ? null : result.get(CaptureResult.SCALER_CROP_REGION);
            float zoom = z != null && z > 1.01f ? z : (c != null && c.width() > 0 ? 4096f / c.width() : OPTICAL);
            float f = Math.max(1f, zoom / OPTICAL);
            int w = Math.round(W / f) & ~1, h = Math.round(H / f) & ~1;
            int l = ((W - w) / 2) & ~1, t = ((H - h) / 2) & ~1;
            return new Rect(l, t, l + w, t + h);
        } catch (Throwable t) {
            return new Rect(0, 0, W, H);
        }
    }
}
