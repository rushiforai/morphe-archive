// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.LogicalCamera.java
package app.morphe.extension.pixelcamera;

import android.annotation.SuppressLint;
import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureResult;

import java.lang.reflect.Method;
import android.util.SizeF;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Il OnePlus riporta i risultati degli scatti con l'ID della fotocamera logica (es. "0") invece di quello
 * dell'obiettivo fisico. HDR+ però vuole le caratteristiche di un obiettivo fisico.
 */
@SuppressWarnings("unused")
public final class LogicalCamera {
    private LogicalCamera() {}

    private static final ThreadLocal<Object> CURRENT = new ThreadLocal<>();
    private static final Map<String, String> PHYSICAL = new ConcurrentHashMap<>();

    public static void remember(Object characteristics) {
        CURRENT.set(characteristics);
    }

    public static Object recall() {
        return CURRENT.get();
    }

    /**
     * Se l'ID è di una fotocamera logica, restituisce il suo obiettivo fisico principale
     * (quello con il sensore più grande); altrimenti l'ID così com'è.
     */
    public static String physicalId(String id) {
        if (id == null) return null;
        String cached = PHYSICAL.get(id);
        if (cached != null) return cached;

        String result = id;
        try {
            CameraManager manager = cameraManager();
            if (manager != null) {
                Set<String> physical = manager.getCameraCharacteristics(id).getPhysicalCameraIds();
                float bestArea = -1f;
                for (String candidate : physical) {
                    SizeF size = manager.getCameraCharacteristics(candidate)
                            .get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE);
                    float area = size == null ? 0f : size.getWidth() * size.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        result = candidate;
                    }
                }
            }
        } catch (Throwable ignored) {
            result = id;
        }
        PHYSICAL.put(id, result);
        return result;
    }

    /**
     * Come physicalId(id), ma prima prova a leggere dal risultato dello scatto quale obiettivo fisico
     * stava scattando davvero (LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_ID), così grandangolo e tele
     * usano i propri dati di calibrazione.
     */
    public static String physicalId(Object result, String id) {
        String fallback = physicalId(id);
        if (fallback == null || fallback.equals(id) || result == null) return fallback;
        try {
            Object active = readResultKey(result, CaptureResult.LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_ID);
            if (active instanceof String) {
                CameraManager manager = cameraManager();
                if (manager != null && manager.getCameraCharacteristics(id).getPhysicalCameraIds().contains(active)) {
                    setLastActive((String) active);
                    return (String) active;
                }
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    /**
     * Ritaglio per HDR+: l'app prende SCALER_CROP_REGION, che è nelle coordinate della camera logica (quella
     * principale). Quando il driver passa al teleobiettivo, i fotogrammi arrivano dal sensore della tele e quel
     * ritaglio va applicato nelle sue coordinate: altrimenti lo zoom viene applicato due volte (es. 20x digitale
     * sopra 3,4x ottico = 68x) e HDR+ lavora su pochi pixel ingranditi. Il driver fornisce già il ritaglio giusto
     * nelle coordinate del sensore fisico attivo (LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_SENSOR_CROP_REGION).
     */
    private static final ThreadLocal<Object> CROP_RESULT = new ThreadLocal<>();
    /** Ultimo obiettivo fisico attivo visto nei risultati (per quando il risultato del ritaglio non lo riporta). */
    private static volatile String lastActive;
    private static final String ZTAG = "EuthopiarZoom";

    private static volatile long lastActiveAt;

    static String lastActive() {
        return lastActive;
    }

    /** L'obiettivo fisico attivo, solo se visto in un risultato negli ultimi maxAgeMs (non quello di uno scatto vecchio). */
    static String freshActive(long maxAgeMs) {
        String id = lastActive;
        return id != null && android.os.SystemClock.elapsedRealtime() - lastActiveAt <= maxAgeMs ? id : null;
    }

    static void setLastActive(String id) {
        lastActive = id;
        lastActiveAt = android.os.SystemClock.elapsedRealtime();
    }

    public static void rememberResult(Object result) {
        CROP_RESULT.set(result);
        SfIsp.remember(result);
    }

    public static android.graphics.Rect physicalCrop(android.graphics.Rect logicalCrop) {
        Object result = CROP_RESULT.get();
        CROP_RESULT.remove();
        if (logicalCrop == null || logicalCrop.isEmpty()) return logicalCrop;
        if (!SfSettings.bool(SfSettings.TELE_CROP, true)) return logicalCrop;
        // Con "zoom come OnePlus" il ritaglio dei risultati non è quello chiesto: si usa quello equivalente allo zoom.
        if (SfZoom.enabled()) logicalCrop = SfZoom.syntheticCrop(result, logicalCrop);
        String active = null;
        if (result != null) {
            if (android.os.Build.VERSION.SDK_INT >= 35) {
                try {
                    Object crop = readResultKey(result, CaptureResult.LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_SENSOR_CROP_REGION);
                    if (crop instanceof android.graphics.Rect && !((android.graphics.Rect) crop).isEmpty()) {
                        android.util.Log.i(ZTAG, "ritaglio dal driver: " + ((android.graphics.Rect) crop).toShortString());
                        return (android.graphics.Rect) crop;
                    }
                } catch (Throwable t) {
                    android.util.Log.w(ZTAG, "ritaglio del driver non leggibile: " + t);
                }
            }
            try {
                Object a = readResultKey(result, CaptureResult.LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_ID);
                if (a instanceof String) active = (String) a;
            } catch (Throwable t) {
                android.util.Log.w(ZTAG, "obiettivo attivo non leggibile: " + t);
            }
        }
        if (active == null) active = lastActive;
        if (active == null) {
            android.util.Log.w(ZTAG, "obiettivo attivo sconosciuto, ritaglio invariato " + logicalCrop.toShortString());
            return logicalCrop;
        }
        try {
            android.graphics.Rect c = convertCrop(logicalCrop, active);
            if (c != null) return c;
            android.util.Log.i(ZTAG, "obiettivo " + active + ": ritaglio invariato " + logicalCrop.toShortString());
        } catch (Throwable t) {
            android.util.Log.e(ZTAG, "ritaglio della tele non calcolato: " + t);
        }
        return logicalCrop;
    }

    private static final Map<String, String> LOGICAL_OF = new ConcurrentHashMap<>();

    /** Camera logica che contiene l'obiettivo fisico indicato. */
    private static String logicalOf(CameraManager manager, String physical) throws Exception {
        String cached = LOGICAL_OF.get(physical);
        if (cached != null) return cached;
        for (String id : manager.getCameraIdList()) {
            if (manager.getCameraCharacteristics(id).getPhysicalCameraIds().contains(physical)) {
                LOGICAL_OF.put(physical, id);
                return id;
            }
        }
        return null;
    }

    /** Campo visivo relativo: lunghezza focale divisa per la diagonale del sensore. */
    private static double fovScale(CameraCharacteristics c) {
        float[] f = c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
        SizeF size = c.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE);
        if (f == null || f.length == 0 || size == null) return 0;
        return f[0] / Math.hypot(size.getWidth(), size.getHeight());
    }

    /**
     * Converte il ritaglio dalla camera logica all'obiettivo fisico attivo: lo zoom totale resta quello chiesto,
     * ma si toglie la parte già fatta otticamente dall'obiettivo (es. 14,4x su una tele da 3,4x = 4,2x digitale).
     */
    static android.graphics.Rect convertCrop(android.graphics.Rect crop, String physical) throws Exception {
        CameraManager manager = cameraManager();
        if (manager == null) return null;
        String logical = logicalOf(manager, physical);
        if (logical == null) { android.util.Log.w(ZTAG, "camera logica di " + physical + " non trovata"); return null; }
        CameraCharacteristics lc = manager.getCameraCharacteristics(logical);
        CameraCharacteristics pc = manager.getCameraCharacteristics(physical);
        // La camera logica ha il campo visivo dell'obiettivo principale; se non riporta i suoi dati si usa il
        // sensore più grande tra quelli fisici.
        double logicalScale = fovScale(lc);
        if (!(logicalScale > 0)) logicalScale = fovScale(manager.getCameraCharacteristics(physicalId(logical)));
        double ratio = fovScale(pc) / logicalScale;
        if (!(ratio > 0) || Math.abs(ratio - 1) < 0.05) return null; // stesso obiettivo della logica
        android.graphics.Rect la = lc.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
        android.graphics.Rect pa = pc.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
        if (la == null || pa == null) return null;

        double zoom = la.width() / (double) crop.width();
        double physZoom = Math.max(1.0, zoom / ratio);
        double w = pa.width() / physZoom;
        double h = w * crop.height() / (double) crop.width();
        if (h > pa.height()) { h = pa.height(); w = h * crop.width() / (double) crop.height(); }
        // Stesso centro relativo, limitato all'area del sensore.
        double cx = pa.left + (crop.exactCenterX() - la.left) / la.width() * pa.width();
        double cy = pa.top + (crop.exactCenterY() - la.top) / la.height() * pa.height();
        cx = Math.max(pa.left + w / 2, Math.min(pa.right - w / 2, cx));
        cy = Math.max(pa.top + h / 2, Math.min(pa.bottom - h / 2, cy));
        android.graphics.Rect r = new android.graphics.Rect(
                (int) Math.round(cx - w / 2), (int) Math.round(cy - h / 2),
                (int) Math.round(cx + w / 2), (int) Math.round(cy + h / 2));
        android.util.Log.i("EuthopiarZoom", "obiettivo " + physical + ": ottico " + String.format("%.2f", ratio)
                + "x, zoom " + String.format("%.2f", zoom) + "x -> digitale " + String.format("%.2f", physZoom)
                + "x, ritaglio " + r.toShortString());
        return r;
    }

    private static final Map<Class<?>, Method> READERS = new ConcurrentHashMap<>();

    /** Il risultato dell'app ha un metodo (CaptureResult.Key) -> Object: lo cerchiamo per tipo. */
    static Object readResultKey(Object result, CaptureResult.Key<?> key) throws Exception {
        Method reader = READERS.get(result.getClass());
        if (reader == null) {
            for (Method m : result.getClass().getMethods()) {
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 1 && params[0] == CaptureResult.Key.class && m.getReturnType() == Object.class) {
                    reader = m;
                    break;
                }
            }
            if (reader == null) return null;
            READERS.put(result.getClass(), reader);
        }
        return reader.invoke(result, key);
    }

    @SuppressLint("PrivateApi")
    static CameraManager cameraManager() throws Exception {
        Context app = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        return app == null ? null : (CameraManager) app.getSystemService(Context.CAMERA_SERVICE);
    }
}
