// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfTele.java
package app.morphe.extension.pixelcamera;

import android.graphics.Rect;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.params.OutputConfiguration;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Tele a piena risoluzione. Quando la tele è attiva il driver mette nel RAW della camera logica l'immagine della
 * tele ridotta alle coordinate della principale (circa 1 MP). La fotocamera OnePlus invece chiede uno stream per
 * ogni obiettivo: qui si aggiunge alla sessione un'uscita RAW16 4096x3072 della camera fisica 4, la si aggancia
 * alle richieste di scatto e quel fotogramma (12 MP) va all'ISP al posto del RAW fuso di HDR+.
 *
 * Opzione tele_full (spenta di default finché non è provata). Con isp_fast la stessa cosa per il sensore principale
 * (camera 2): il RAW dello scatto va subito all ISP (vedi SfIsp).
 */
public final class SfTele {
    private SfTele() {}

    private static final String TAG = "EuthopiarTele";
    static final String PHYS = "4";
    static final int W = PhysRaw.W, H = PhysRaw.H;
    /** Rapporto ottico della tele rispetto alla principale (focali 12,19 / 5,59 e sensori diversi). */
    static final float OPTICAL = 3.41f;

    /** Tele a piena risoluzione (opzione tele_full). */
    static final PhysRaw TELE = new PhysRaw(PHYS, TAG);
    /** Sensore principale allo scatto: sviluppo sull'ISP senza aspettare il RAW fuso di HDR+ (opzione isp_fast). */
    static final PhysRaw MAIN = new PhysRaw("2", "EuthopiarFast", true);

    static boolean enabled() {
        return SfSettings.bool(SfSettings.TELE_FULL, false) && SfIsp.enabled();
    }

    static boolean fastEnabled() {
        return SfSettings.bool(SfSettings.ISP_FAST, true) && SfIsp.enabled();
    }

    /** Uscite della sessione dell'app: si aggiungono le RAW fisiche delle opzioni accese. */
    public static List<?> outputs(List<?> outs) {
        try {
            if (outs == null || outs.isEmpty() || !(outs.get(0) instanceof OutputConfiguration)) return outs;
            List<Object> l = new ArrayList<>(outs);
            if (fastEnabled()) PhysRaw.scanOutputs(outs);
            if (fastEnabled()) add(l, MAIN);
            if (enabled()) add(l, TELE);
            if (l.size() != outs.size()) Log.i(TAG, "sessione: " + outs.size() + " -> " + l.size() + " uscite");
            return l;
        } catch (Throwable t) {
            Log.w(TAG, "uscite RAW fisiche non aggiunte: " + t);
            return outs;
        }
    }

    private static void add(List<Object> l, PhysRaw p) {
        OutputConfiguration oc = p.output();
        if (oc == null) return;
        l.add(oc);
        Log.i(TAG, "sessione: aggiunta uscita RAW10 " + W + "x" + H + " della camera fisica " + p.id);
    }

    /** Chiamato a ogni CaptureRequest.Builder.set dell'app (da SfZoom.set). */
    static void onBuilder(CaptureRequest.Builder b) {
        try {
            if (b == null || !SfIsp.enabled()) return;
            if (fastEnabled() && MAIN.onBuilder(b)) SfIsp.onFastRequest();
            if (enabled()) TELE.onBuilder(b);
        } catch (Throwable t) {
            Log.w(TAG, "richiesta non modificata: " + t);
        }
    }

    /** L'ultimo fotogramma della tele se arrivato negli ultimi maxAgeMs (poi viene consumato). */
    static byte[] take(long maxAgeMs) {
        return TELE.take(maxAgeMs);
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
