// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfZoom.java
package app.morphe.extension.pixelcamera;

import android.graphics.Rect;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.params.MeteringRectangle;
import android.util.Log;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * "Zoom come OnePlus": la Pixel Camera chiede lo zoom con un ritaglio (SCALER_CROP_REGION). Il driver OnePlus
 * applica quel ritaglio così com'è anche al sensore della tele, quindi lo zoom viene moltiplicato per l'ottica
 * (5x diventa circa 17x). L'app OnePlus invece usa CONTROL_ZOOM_RATIO con il ritaglio a pieno campo, e il driver
 * sceglie l'obiettivo e ritaglia correttamente. Qui ogni ritaglio diventa zoom ratio + campo pieno.
 *
 * Tutte le chiamate CaptureRequest.Builder.set dell'app passano da set(); se l'opzione è spenta il valore va
 * al builder senza modifiche.
 */
public final class SfZoom {
    private SfZoom() {}

    private static final String TAG = "EuthopiarZoom";

    /** Stato per ogni builder: zoom e ritaglio originale chiesti dall'app. */
    private static final class State {
        float zoom = 1f;
        Rect crop;
    }

    private static final Map<CaptureRequest.Builder, State> STATES = new WeakHashMap<>();
    /** Regioni di misura già convertite da noi (per non convertirle due volte). */
    private static final Set<Object> CONVERTED = Collections.newSetFromMap(Collections.synchronizedMap(new IdentityHashMap<>()));
    private static volatile Rect array;
    private static volatile float lastZoom = 1f;
    private static volatile boolean broken;

    static boolean enabled() {
        return !broken && SfSettings.bool(SfSettings.ZOOM_RATIO, false);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void set(CaptureRequest.Builder builder, CaptureRequest.Key key, Object value) {
        try {
            SfExtraKeys.apply(builder);
        } catch (Throwable ignored) {
        }
        SfTele.onBuilder(builder);
        if (!enabled() || builder == null || key == null) {
            builder.set(key, value);
            return;
        }
        try {
            if (key.equals(CaptureRequest.SCALER_CROP_REGION) && value instanceof Rect) {
                onCrop(builder, (Rect) value);
                return;
            }
            if (key.equals(CaptureRequest.CONTROL_ZOOM_RATIO) && value instanceof Float) {
                State s = state(builder, false);
                // L'app lascia lo zoom ratio a 1: se abbiamo già calcolato uno zoom dal ritaglio, resta quello.
                if (s != null && s.zoom > 1f && Math.abs((Float) value - 1f) < 0.001f) {
                    builder.set(key, s.zoom);
                    return;
                }
            }
            if (isRegionKey(key) && value instanceof MeteringRectangle[]) {
                State s = state(builder, false);
                if (s != null && s.crop != null && s.zoom > 1f) {
                    builder.set(key, convert((MeteringRectangle[]) value, s));
                    return;
                }
            }
        } catch (Throwable t) {
            broken = true;
            Log.e(TAG, "zoom ratio disattivato per errore: " + t);
        }
        builder.set(key, value);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void onCrop(CaptureRequest.Builder builder, Rect crop) {
        Rect a = array();
        if (a == null || crop.isEmpty()) {
            builder.set(CaptureRequest.SCALER_CROP_REGION, crop);
            return;
        }
        float zoom = (float) Math.min(a.width() / (double) crop.width(), a.height() / (double) crop.height());
        State s = state(builder, true);
        if (zoom < 1.05f) {
            // Nessuno zoom: margini minimi (stabilizzazione) lasciati come sono.
            s.zoom = 1f;
            s.crop = null;
            builder.set(CaptureRequest.SCALER_CROP_REGION, crop);
            builder.set(CaptureRequest.CONTROL_ZOOM_RATIO, 1f);
            return;
        }
        s.zoom = zoom;
        s.crop = new Rect(crop);
        lastZoom = zoom;
        builder.set(CaptureRequest.SCALER_CROP_REGION, new Rect(a));
        builder.set(CaptureRequest.CONTROL_ZOOM_RATIO, zoom);
        // Regioni di misura impostate prima del ritaglio: ora vanno convertite.
        for (CaptureRequest.Key k : new CaptureRequest.Key[]{
                CaptureRequest.CONTROL_AF_REGIONS, CaptureRequest.CONTROL_AE_REGIONS, CaptureRequest.CONTROL_AWB_REGIONS}) {
            Object v = builder.get(k);
            if (v instanceof MeteringRectangle[] && !CONVERTED.contains(v)) {
                builder.set(k, convert((MeteringRectangle[]) v, s));
            }
        }
    }

    /**
     * Con lo zoom ratio le regioni sono nelle coordinate del campo zoomato, esteso a tutto il sensore:
     * un punto del ritaglio originale va riportato in proporzione sull'intera area.
     */
    private static MeteringRectangle[] convert(MeteringRectangle[] in, State s) {
        if (CONVERTED.contains(in)) return in;
        Rect a = array();
        MeteringRectangle[] out = new MeteringRectangle[in.length];
        for (int i = 0; i < in.length; i++) {
            MeteringRectangle m = in[i];
            Rect r = m.getRect();
            int l = map(r.left, s.crop.left, s.crop.width(), a.left, a.width());
            int t = map(r.top, s.crop.top, s.crop.height(), a.top, a.height());
            int rr = map(r.right, s.crop.left, s.crop.width(), a.left, a.width());
            int b = map(r.bottom, s.crop.top, s.crop.height(), a.top, a.height());
            if (rr <= l) rr = Math.min(a.right, l + 1);
            if (b <= t) b = Math.min(a.bottom, t + 1);
            out[i] = new MeteringRectangle(new Rect(l, t, rr, b), m.getMeteringWeight());
        }
        CONVERTED.add(out);
        return out;
    }

    private static int map(int v, int from, int fromSize, int to, int toSize) {
        double x = to + (v - from) * (double) toSize / fromSize;
        return (int) Math.round(Math.max(to, Math.min(to + toSize, x)));
    }

    private static boolean isRegionKey(CaptureRequest.Key<?> k) {
        return k.equals(CaptureRequest.CONTROL_AF_REGIONS) || k.equals(CaptureRequest.CONTROL_AE_REGIONS)
                || k.equals(CaptureRequest.CONTROL_AWB_REGIONS);
    }

    private static State state(CaptureRequest.Builder b, boolean create) {
        synchronized (STATES) {
            State s = STATES.get(b);
            if (s == null && create) {
                s = new State();
                STATES.put(b, s);
            }
            return s;
        }
    }

    /** Area attiva del sensore della camera logica posteriore ("0"). */
    private static Rect array() {
        Rect a = array;
        if (a != null) return a;
        try {
            CameraManager m = LogicalCamera.cameraManager();
            if (m != null) {
                a = m.getCameraCharacteristics("0").get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
                array = a;
            }
        } catch (Throwable t) {
            Log.w(TAG, "area del sensore non leggibile: " + t);
        }
        return a;
    }

    /**
     * Per HDR+: con lo zoom ratio il ritaglio nei risultati non è più quello chiesto dall'app. Si ricostruisce
     * il ritaglio equivalente (centrato) dallo zoom del risultato, o dall'ultimo chiesto.
     */
    static Rect syntheticCrop(Object result, Rect fallback) {
        Rect a = array();
        if (a == null) return fallback;
        float zoom = 0f;
        try {
            Object z = LogicalCamera.readResultKey(result, CaptureResult.CONTROL_ZOOM_RATIO);
            if (z instanceof Float) zoom = (Float) z;
        } catch (Throwable ignored) {
        }
        if (!(zoom > 1.01f)) zoom = lastZoom;
        if (!(zoom > 1.01f)) return new Rect(a);
        double w = a.width() / zoom, h = a.height() / zoom;
        Rect r = new Rect((int) Math.round(a.exactCenterX() - w / 2), (int) Math.round(a.exactCenterY() - h / 2),
                (int) Math.round(a.exactCenterX() + w / 2), (int) Math.round(a.exactCenterY() + h / 2));
        Log.i(TAG, "zoom ratio " + zoom + ": ritaglio equivalente " + r.toShortString());
        return r;
    }
}
