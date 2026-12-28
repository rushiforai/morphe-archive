// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfColor.java
package app.morphe.extension.pixelcamera;

import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureResult;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Colori dalla camera fisica giusta.
 *
 * Sul OnePlus 15 la camera "0" vista dalle app è logica e riporta dati di colore segnaposto: matrice colore
 * generica e ordine dei filtri RGGB. I dati veri sono nelle camere fisiche: principale (2, RGGB), grandangolo
 * (3, BGGR) e tele (4, BGGR). Sono gli stessi dei file di calibrazione OnePlus in /odm/etc/camera/dng.
 * Se HDR+ usa i dati della camera 0, i colori vengono sbagliati: dominante giallo-verde, e rosso e blu
 * scambiati sulla tele.
 *
 * 1) preferredPhysical: quando HDR+ sceglie le caratteristiche per uno scatto, usa la camera fisica indicata
 *    nel risultato di quello scatto (LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_ID).
 * 2) characteristic: se HDR+ legge comunque i dati di colore dalla camera logica, li prende dalla camera fisica
 *    che sta scattando.
 */
public final class SfColor {
    private SfColor() {}

    private static final String TAG = "EuthopiarColor";
    private static final ThreadLocal<Boolean> BUSY = new ThreadLocal<>();
    /** Per ogni oggetto caratteristiche dell'app: id della camera logica, "" se non è logica. */
    private static final Map<Object, String> LOGICAL = Collections.synchronizedMap(new WeakHashMap<>());

    private static final Set<CameraCharacteristics.Key<?>> COLOR_KEYS = new HashSet<>();

    static {
        Collections.addAll(COLOR_KEYS,
                CameraCharacteristics.SENSOR_INFO_COLOR_FILTER_ARRANGEMENT,
                CameraCharacteristics.SENSOR_COLOR_TRANSFORM1, CameraCharacteristics.SENSOR_COLOR_TRANSFORM2,
                CameraCharacteristics.SENSOR_FORWARD_MATRIX1, CameraCharacteristics.SENSOR_FORWARD_MATRIX2,
                CameraCharacteristics.SENSOR_CALIBRATION_TRANSFORM1, CameraCharacteristics.SENSOR_CALIBRATION_TRANSFORM2,
                CameraCharacteristics.SENSOR_REFERENCE_ILLUMINANT1, CameraCharacteristics.SENSOR_REFERENCE_ILLUMINANT2,
                CameraCharacteristics.SENSOR_BLACK_LEVEL_PATTERN, CameraCharacteristics.SENSOR_INFO_WHITE_LEVEL);
    }

    static boolean enabled() {
        return SfSettings.bool(SfSettings.PHYSICAL_COLORS, true);
    }

    /**
     * All'inizio della scelta delle caratteristiche per HDR+ (camera logica, fornitore, risultato, camera
     * preferita). Se non c'è una camera preferita, restituisce quella fisica attiva nello scatto.
     */
    public static Object preferredPhysical(Object logical, Object provider, Object result, Object current) {
        SfIsp.remember(result);
        if (current != null || logical == null || result == null || !enabled()) return current;
        try {
            Object a = LogicalCamera.readResultKey(result, CaptureResult.LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_ID);
            if (!(a instanceof String)) return null;
            String active = (String) a;
            LogicalCamera.setLastActive(active);
            Object id = findId(logical, active);
            if (id != null) Log.i(TAG, "scatto con la camera fisica " + active);
            else Log.w(TAG, "camera fisica " + active + " non tra quelle note all'app");
            return id;
        } catch (Throwable t) {
            Log.w(TAG, "camera fisica dello scatto non letta: " + t);
            return null;
        }
    }

    /** Cerca tra gli insiemi della camera logica l'oggetto id con quel nome. */
    private static Object findId(Object logical, String name) throws Exception {
        for (Method m : logical.getClass().getMethods()) {
            if (m.getParameterTypes().length != 0 || !Set.class.isAssignableFrom(m.getReturnType())) continue;
            Object set = m.invoke(logical);
            if (!(set instanceof Set)) continue;
            for (Object o : (Set<?>) set) {
                if (o != null && name.equals(stringField(o))) return o;
            }
        }
        return null;
    }

    private static String stringField(Object o) {
        if (o instanceof String) return (String) o;
        for (Field f : o.getClass().getFields()) {
            if (f.getType() == String.class && !Modifier.isStatic(f.getModifiers())) {
                try {
                    return (String) f.get(o);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static volatile boolean zoomLogged;

    /**
     * L'app zooma col ritaglio (zoom ratio sempre 1, cioè la principale) ma scrive sull'etichetta ritaglio × minimo
     * del range: con [0,67, 20] la principale appare "0,7×" e il "2×" è un 3× vero. Con minimo 1,0 l'etichetta
     * corrisponde allo zoom vero.
     */
    @SuppressWarnings("unchecked")
    private static Object zoomRange(Object value) {
        try {
            if (!(value instanceof android.util.Range) || !SfSettings.bool(SfSettings.ZOOM_START_1X, true)) return value;
            android.util.Range<Float> r = (android.util.Range<Float>) value;
            if (r.getLower() >= 1f) return value;
            if (!zoomLogged) {
                zoomLogged = true;
                Log.i(TAG, "zoom: range " + r + " -> [1.0, " + r.getUpper() + "] (avvio a 1x)");
            }
            return new android.util.Range<>(1f, r.getUpper());
        } catch (Throwable t) {
            return value;
        }
    }

    /** Ritorno degli altri lettori delle caratteristiche (senza oggetto): solo il range di zoom. */
    public static Object characteristicZoom(CameraCharacteristics.Key<?> key, Object value) {
        if (key != null && key.equals(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)) return zoomRange(value);
        return value;
    }

    /** Chiamato al ritorno del lettore delle caratteristiche dell'app (oggetto, chiave, valore). */
    public static Object characteristic(Object chars, CameraCharacteristics.Key<?> key, Object value) {
        if (key != null && key.equals(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)) return zoomRange(value);
        if (key == null || !COLOR_KEYS.contains(key)) return value;
        Object v = physicalValue(chars, key, value);
        if (Boolean.TRUE.equals(BUSY.get())) return v;
        BUSY.set(true);
        try {
            String cam = cameraOf(chars);
            if (cam == null) cam = LogicalCamera.lastActive();
            Object c = SfCalibration.override(key, cam, v);
            if (c != null) {
                Log.i(TAG, key.getName() + ": calibrazione OnePlus della camera " + cam);
                return c;
            }
        } catch (Throwable t) {
            Log.w(TAG, "calibrazione non applicata: " + t);
        } finally {
            BUSY.remove();
        }
        return v;
    }

    private static volatile String lastCfaLog;
    private static final java.util.Map<String, Integer> PHYS_CFA = new java.util.concurrent.ConcurrentHashMap<>();

    /** Ordine dei filtri dichiarato dalla camera fisica (anche se non pubblica), letto una volta. */
    static Integer physicalCfa(String id) {
        Integer v = PHYS_CFA.get(id);
        if (v != null) return v < 0 ? null : v;
        try {
            Object o = LogicalCamera.cameraManager().getCameraCharacteristics(id)
                    .get(CameraCharacteristics.SENSOR_INFO_COLOR_FILTER_ARRANGEMENT);
            v = o instanceof Integer ? (Integer) o : -1;
        } catch (Throwable t) {
            v = -1;
        }
        PHYS_CFA.put(id, v);
        return v < 0 ? null : v;
    }

    private static Object physicalValue(Object chars, CameraCharacteristics.Key<?> key, Object value) {
        if (key.equals(CameraCharacteristics.SENSOR_INFO_COLOR_FILTER_ARRANGEMENT)
                && !Boolean.TRUE.equals(BUSY.get())) {
            BUSY.set(true);
            try {
                String cam = cameraOf(chars);
                String k = SfSettings.cfaKey(cam);
                int forced = k == null ? -1 : SfSettings.integer(k, -1);
                String msg = "ordine filtri colore letto: camera " + cam + ", dichiarato " + value
                        + (forced >= 0 ? ", forzato a " + forced : "");
                if (!msg.equals(lastCfaLog)) {
                    lastCfaLog = msg;
                    Log.i(TAG, msg);
                }
                if (forced >= 0) return forced;
                // HDR+ legge l'ordine dei filtri dalla camera logica (RGGB) anche quando lo scatto è della
                // tele o dell'ultragrandangolo (BGGR): i colori escono con rosso e blu scambiati (tele blu).
                // Se non si sa di che camera è l'oggetto, vale quello della camera fisica attiva nello scatto.
                // Solo l'RGGB della camera logica (0) va convertito, e solo con l'obiettivo attivo visto da poco:
                // un oggetto che dichiara già BGGR è quello della tele/UW e va lasciato così (convertirlo a RGGB
                // dava la tele blu), e un obiettivo di uno scatto vecchio darebbe il BGGR anche alla principale.
                if (cam == null && enabled() && Integer.valueOf(0).equals(value)) {
                    String active = LogicalCamera.freshActive(2000);
                    Integer phys = active == null ? null : physicalCfa(active);
                    if (phys != null && phys != 0) {
                        String m2 = "ordine filtri colore: " + value + " -> " + phys + " (camera fisica " + active + ")";
                        if (!m2.equals(lastCfaLog)) {
                            lastCfaLog = m2;
                            Log.i(TAG, m2);
                        }
                        return phys;
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "ordine filtri colore non forzato: " + t);
            } finally {
                BUSY.remove();
            }
        }
        if (Boolean.TRUE.equals(BUSY.get())) return value;
        BUSY.set(true);
        try {
            if (!enabled()) return value;
            String logical = logicalId(chars);
            if (logical == null || logical.isEmpty()) return value;
            String active = LogicalCamera.lastActive();
            CameraManager m = LogicalCamera.cameraManager();
            if (active == null || m == null) return value;
            if (!m.getCameraCharacteristics(logical).getPhysicalCameraIds().contains(active)) return value;
            Object v = m.getCameraCharacteristics(active).get(key);
            if (v == null) return value;
            Log.i(TAG, key.getName() + ": dalla camera fisica " + active + " invece della logica " + logical);
            return v;
        } catch (Throwable t) {
            Log.w(TAG, "dato di colore non sostituito: " + t);
            return value;
        } finally {
            BUSY.remove();
        }
    }

    /**
     * Camera fisica che l'oggetto caratteristiche rappresenta: per una camera logica quella che sta scattando,
     * altrimenti quella con la stessa focale.
     */
    private static String cameraOf(Object chars) throws Exception {
        String logical = logicalId(chars);
        if (!logical.isEmpty()) return LogicalCamera.lastActive();
        float own = focalOf(chars);
        CameraManager m = LogicalCamera.cameraManager();
        if (m == null || own <= 0f) return null;
        Set<String> ids = new HashSet<>();
        for (String id : m.getCameraIdList()) {
            ids.add(id);
            ids.addAll(m.getCameraCharacteristics(id).getPhysicalCameraIds());
        }
        String best = null;
        for (String id : ids) {
            CameraCharacteristics c = m.getCameraCharacteristics(id);
            if (c.getPhysicalCameraIds().size() > 1) continue;
            Integer facing = c.get(CameraCharacteristics.LENS_FACING);
            if (facing != null && facing != CameraCharacteristics.LENS_FACING_BACK) continue;
            float[] fl = c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
            if (fl != null && fl.length > 0 && Math.abs(fl[0] - own) < 0.05f) best = id;
        }
        return best;
    }

    private static float focalOf(Object chars) {
        for (Method g : chars.getClass().getMethods()) {
            Class<?>[] p = g.getParameterTypes();
            if (p.length != 1 || p[0] != CameraCharacteristics.Key.class || g.getReturnType() != Object.class) continue;
            try {
                Object f = g.invoke(chars, CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
                if (f instanceof float[] && ((float[]) f).length > 0) return ((float[]) f)[0];
            } catch (Throwable ignored) {
            }
        }
        return 0f;
    }

    /** Id della camera logica a cui corrisponde l'oggetto caratteristiche, "" se è una camera fisica. */
    private static String logicalId(Object chars) throws Exception {
        String cached = LOGICAL.get(chars);
        if (cached != null) return cached;
        String result = "";
        CameraManager m = LogicalCamera.cameraManager();
        if (m != null) {
            for (Method g : chars.getClass().getMethods()) {
                if (g.getParameterTypes().length != 0 || !Set.class.isAssignableFrom(g.getReturnType())) continue;
                Object set = g.invoke(chars);
                if (!(set instanceof Set) || ((Set<?>) set).size() < 2) continue;
                Set<String> names = new HashSet<>();
                for (Object o : (Set<?>) set) {
                    String s = o == null ? null : stringField(o);
                    if (s != null) names.add(s);
                }
                for (String id : m.getCameraIdList()) {
                    Set<String> phys = m.getCameraCharacteristics(id).getPhysicalCameraIds();
                    if (phys.size() > 1 && phys.containsAll(names) && !names.isEmpty()) {
                        result = id;
                        break;
                    }
                }
                if (!result.isEmpty()) break;
            }
        }
        LOGICAL.put(chars, result);
        return result;
    }
}
