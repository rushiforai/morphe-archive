package org.ungoogled.ui;

import android.content.Context;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.location.Location;
import android.os.SystemClock;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Live Google Maps camera reader & verified geo-to-screen / screen-to-geo projection bridge.
 * Reads Lblyw.d (Optional&lt;bjow&gt; refreshed from nativeGetCameraAnimatedPosition), Laoqa;
 * screen RectF -&gt; LatLngBounds converter, main-map camera slots, and 4-slot bjow.&lt;init&gt; ring.
 */
final class MapsCameraBridge {
    private MapsCameraBridge() {}

    private static final Object[] recentCamPositions = new Object[4];
    private static final long[] recentCamWrittenElapsed = new long[4];
    private static volatile int recentCamWriteIdx = 0;
    private static volatile Object latestVerifiedCamPos = null;
    static volatile double lastLiveCamLat = Double.NaN, lastLiveCamLng = Double.NaN;
    static volatile float lastLiveCamZoom = Float.NaN;
    private static volatile float lastLiveCamBearing = 0f, lastLiveCamTilt = 0f;
    private static volatile long lastLiveCamAtElapsed = 0L;
    private static volatile long navEndedAtElapsed = 0L;

    private static volatile WeakReference<Object> sharedCameraRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> cameraReaderRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> boundsConverterRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> mapCameraRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> verifiedMapCameraRef = new WeakReference<>(null);
    private static final int MAX_CAM_SLOTS = 12;
    private static final WeakReference<?>[] camSlotRefs = new WeakReference<?>[MAX_CAM_SLOTS];
    private static final long[] camSlotElapsed = new long[MAX_CAM_SLOTS];
    private static final boolean[] camSlotNav = new boolean[MAX_CAM_SLOTS];
    private static final boolean[] camSlotFromAoqa = new boolean[MAX_CAM_SLOTS];
    private static final boolean[] camSlotActuallyMoved = new boolean[MAX_CAM_SLOTS];
    private static final long[] camSlotChangedElapsed = new long[MAX_CAM_SLOTS];
    private static final double[] camSlotLastLat = new double[MAX_CAM_SLOTS];
    private static final double[] camSlotLastLng = new double[MAX_CAM_SLOTS];
    private static final float[] camSlotLastZoom = new float[MAX_CAM_SLOTS];
    private static final float[] camSlotLastBearing = new float[MAX_CAM_SLOTS];
    private static final float[] camSlotLastTilt = new float[MAX_CAM_SLOTS];
    private static final ConcurrentHashMap<Class<?>, Method> mapCamPosMethods = new ConcurrentHashMap<>();

    private static volatile long lastSlotPollElapsed = 0L;
    private static volatile double readerLastLat = Double.NaN, readerLastLng = Double.NaN;
    private static volatile float readerLastZoom = Float.NaN, readerLastBearing = 0f, readerLastTilt = 0f;
    private static volatile long readerChangedElapsed = 0L;
    private static volatile long bestCamSlotChangedElapsed = 0L;
    private static volatile long bestGenuineSlotMovedElapsed = 0L;
    private static volatile long lastRecentCamChangedElapsed = 0L;
    private static volatile float lastMeasuredScaleRatio = 1.0f;
    private static volatile double recentLastLat = Double.NaN, recentLastLng = Double.NaN;
    private static volatile float recentLastZoom = Float.NaN, recentLastBearing = 0f, recentLastTilt = 0f;

    private static final class QueryDepthThreadLocal extends ThreadLocal<int[]> {
        @Override
        protected int[] initialValue() {
            return new int[1];
        }
    }

    private static final ThreadLocal<int[]> INTERNAL_CAM_QUERY_DEPTH = new QueryDepthThreadLocal();

    private static void enterInternalCamQuery() {
        INTERNAL_CAM_QUERY_DEPTH.get()[0]++;
    }

    private static void exitInternalCamQuery() {
        int[] d = INTERNAL_CAM_QUERY_DEPTH.get();
        if (d[0] > 0) d[0]--;
    }

    private static volatile Object synthesizedBoundsConverter = null;
    private static volatile boolean boundsConverterInitTried = false;
    private static volatile boolean synthesizedBoundsBroken = false;
    private static Method boundsRectMethod;
    private static Field boundsSwField, boundsNeField;
    private static Field boundsLatField, boundsLngField;

    private static boolean nativeGtsCoordInitTried = false;
    private static Class<?> nativeGtsLatLngClass;
    private static Constructor<?> nativeGtsLatLngCtor;
    private static Method nativeGtsLatLngFactory;
    private static Class<?> nativeGtsPointClass;
    private static Constructor<?> nativeGtsPointCtor;
    private static Method nativeGtsPointFactory;
    private static String nativeGtsMethodName = "";
    private static final ConcurrentHashMap<Class<?>, Method> nativeGtsMethodsByClass = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, List<Method>> nativeGtsAllMethodsByClass = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Boolean> nativeGtsClassMisses = new ConcurrentHashMap<>();
    private static volatile int nativeGtsOffsetX = 0;
    private static volatile int nativeGtsOffsetY = 0;
    private static volatile int nativeGtsVerifiedCamHash = 0;

    private static boolean nativeStgInitTried = false;
    private static String nativeStgMethodName = "";
    private static final ConcurrentHashMap<Class<?>, List<Method>> nativeStgMethodsByClass = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Boolean> nativeStgClassMisses = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Method> mapCamBoundsMethods = new ConcurrentHashMap<>();

    // Cached 3D planar projective homography from 4+1 verified Laoqa screen probes
    private static final double[] cachedHomParams = new double[11];
    private static boolean cachedHomValid = false;
    private static int cachedHomCamHash = 0;
    private static int cachedHomW = 0, cachedHomH = 0;
    private static double cachedHomLat = Double.NaN, cachedHomLng = Double.NaN;
    private static float cachedHomZoom = Float.NaN, cachedHomBearing = 0f, cachedHomTilt = 0f;
    private static long cachedHomElapsed = 0L;
    private static volatile float navPivotYFrac = 0.72f;

    private static volatile String diagActiveTier = "";
    private static volatile String diagVpSrc = "";
    private static volatile float diagPivotX = 0f, diagPivotY = 0f;
    private static volatile long diagLastLogMs = 0L;

    private static boolean camIntrospected;
    private static Field camReaderField;      // blyz.x
    private static Field camOptionalField;    // blyw.d
    private static Method optIsPresentMethod;
    private static Method optGetMethod;
    private static Field posZoomField;        // bjow.q
    private static Field posBearingField;
    private static Field posTiltField;
    private static Field posTargetField;
    private static Method posTargetMethod;

    private static volatile boolean dynamicSpecInitTried = false;
    private static String specBoundsConvClass = "aoqa";
    private static String specBoundsConvField = "b";
    private static String specBoundsClass = "bjax";
    private static String specBoundsSwField = "a";
    private static String specBoundsNeField = "b";
    private static String specLatLngClass = "bjaw";
    private static String specLatLngLatField = "a";
    private static String specLatLngLngField = "b";
    private static String specPointClass = "bjbd";
    private static String specPointLatMethod = "b";
    private static String specPointLngMethod = "d";
    private static String specCamPosClass = "bjow";

    private static void initDynamicSpecIfNeeded() {
        if (dynamicSpecInitTried) return;
        dynamicSpecInitTried = true;
        String spec = MobileSpeedCameras.cameraSpec();
        if (spec == null || spec.isEmpty()) return;
        String bc = parseSpecValue(spec, "bc");
        if (!bc.isEmpty()) specBoundsConvClass = bc;
        String bcf = parseSpecValue(spec, "bcf");
        if (!bcf.isEmpty()) specBoundsConvField = bcf;
        String bds = parseSpecValue(spec, "bds");
        if (!bds.isEmpty()) specBoundsClass = bds;
        String bdssf = parseSpecValue(spec, "bdssf");
        if (!bdssf.isEmpty()) specBoundsSwField = bdssf;
        String bdsnf = parseSpecValue(spec, "bdsnf");
        if (!bdsnf.isEmpty()) specBoundsNeField = bdsnf;
        String ll = parseSpecValue(spec, "ll");
        if (!ll.isEmpty()) specLatLngClass = ll;
        String llaf = parseSpecValue(spec, "llaf");
        if (!llaf.isEmpty()) specLatLngLatField = llaf;
        String llbf = parseSpecValue(spec, "llbf");
        if (!llbf.isEmpty()) specLatLngLngField = llbf;
        String pt = parseSpecValue(spec, "pt");
        if (!pt.isEmpty()) specPointClass = pt;
        String ptm = parseSpecValue(spec, "ptm");
        if (!ptm.isEmpty()) {
            String[] parts = ptm.split(",");
            if (parts.length >= 1 && !parts[0].trim().isEmpty()) specPointLatMethod = parts[0].trim();
            if (parts.length >= 2 && !parts[1].trim().isEmpty()) specPointLngMethod = parts[1].trim();
        }
        String cp = parseSpecValue(spec, "cp");
        if (!cp.isEmpty()) specCamPosClass = cp;
    }

    static boolean isLatLngOrPointType(Class<?> c) {
        if (c == null) return false;
        initDynamicSpecIfNeeded();
        String name = c.getName();
        return specLatLngClass.equals(name)
                || specPointClass.equals(name)
                || hasLatLngDoubleFields(c);
    }

    private static final int TARGET_NONE = 0;
    private static final int TARGET_LATLNG_FIELDS = 1;
    private static final int TARGET_POINT_METHODS = 2;
    private static final int TARGET_NESTED_METHOD_LATLNG = 3;
    private static final int TARGET_NESTED_METHOD_POINT = 4;
    private static final int TARGET_NESTED_FIELD_LATLNG = 5;
    private static final int TARGET_NESTED_FIELD_POINT = 6;
    private static final int TARGET_TOSTRING = 7;
    private static int targetMode = TARGET_NONE;
    private static Method pointLatMethod, pointLngMethod;
    private static Field latLngLatField, latLngLngField;
    private static Method nestedUnwrapMethod;
    private static Field nestedUnwrapField;

    static void onCameraPosition(Object camPos) {
        if (camPos == null) return;
        long now = SystemClock.elapsedRealtime();
        int next = (recentCamWriteIdx + 1) & 3;
        recentCamPositions[next] = camPos;
        recentCamWrittenElapsed[next] = now;
        recentCamWriteIdx = next;
        try {
            MobileSpeedCameras.MapViewport vp = extractViewportFromPos(camPos, 1080, 2200, 2.625f, "bjow");
            if (vp != null) {
                boolean changed = Double.isNaN(recentLastLat)
                        || Math.abs(vp.lat - recentLastLat) > 1.5e-6
                        || Math.abs(vp.lng - recentLastLng) > 1.5e-6
                        || Math.abs(vp.zoom - recentLastZoom) > 0.004f
                        || Math.abs(vp.bearing - recentLastBearing) > 0.15f
                        || Math.abs(vp.tilt - recentLastTilt) > 0.15f;
                if (changed) {
                    recentLastLat = vp.lat;
                    recentLastLng = vp.lng;
                    recentLastZoom = vp.zoom;
                    recentLastBearing = vp.bearing;
                    recentLastTilt = vp.tilt;
                    lastRecentCamChangedElapsed = now;
                    MobileCameraOverlay.notifyCameraActivity();
                }
            }
        } catch (Throwable ignored) {}
        MobileSpeedCameras.triggerInitialCamPollIfNeeded(950L);
    }

    static void onSharedCamera(Object controller) {
        if (controller != null) {
            sharedCameraRef = new WeakReference<>(controller);
            try {
                if (camReaderField == null) {
                    String rxName = parseSpecValue(MobileSpeedCameras.cameraSpec(), "crx");
                    if (rxName.isEmpty()) rxName = "x";
                    Field fx = controller.getClass().getDeclaredField(rxName);
                    fx.setAccessible(true);
                    camReaderField = fx;
                }
                Object r = camReaderField.get(controller);
                if (r != null) {
                    onCameraReader(r);
                }
            } catch (Throwable ignored) {}
            MobileSpeedCameras.triggerInitialCamPollIfNeeded(900L);
        }
    }

    static void onCameraReader(Object reader) {
        if (reader == null) return;
        cameraReaderRef = new WeakReference<>(reader);
        try {
            if (camOptionalField == null) {
                String optName = parseSpecValue(MobileSpeedCameras.cameraSpec(), "crd");
                if (optName.isEmpty()) optName = "d";
                Field fd = reader.getClass().getDeclaredField(optName);
                fd.setAccessible(true);
                camOptionalField = fd;
            }
            Object opt = camOptionalField.get(reader);
            if (opt != null) {
                if (optIsPresentMethod == null) {
                    optIsPresentMethod = opt.getClass().getMethod("isPresent");
                    optGetMethod = opt.getClass().getMethod("get");
                }
                if (Boolean.TRUE.equals(optIsPresentMethod.invoke(opt))) {
                    Object pos = optGetMethod.invoke(opt);
                    if (pos != null) {
                        latestVerifiedCamPos = pos;
                        updateReaderChangeClockIfMoved(pos);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    static void onBoundsConverter(Object conv) {
        if (conv != null) {
            boundsConverterRef = new WeakReference<>(conv);
        }
    }

    static void onAoqaCamera(Object cam) {
        recordCameraSlot(cam, true);
    }

    static void onMapCamera(Object cam) {
        recordCameraSlot(cam, false);
    }

    private static void recordCameraSlot(Object cam, boolean fromAoqa) {
        if (cam == null || INTERNAL_CAM_QUERY_DEPTH.get()[0] > 0) return;
        mapCameraRef = new WeakReference<>(cam);
        long now = SystemClock.elapsedRealtime();
        boolean nav = MobileSpeedCameras.isNavigatingSnapshot();
        synchronized (camSlotRefs) {
            int match = -1;
            int oldestIdx = 0;
            long oldestTs = Long.MAX_VALUE;
            for (int i = 0; i < MAX_CAM_SLOTS; i++) {
                Object existing = camSlotRefs[i] != null ? camSlotRefs[i].get() : null;
                if (existing == cam) {
                    match = i;
                    break;
                }
                if (existing == null) {
                    match = i;
                    break;
                }
                if (camSlotElapsed[i] < oldestTs) {
                    oldestTs = camSlotElapsed[i];
                    oldestIdx = i;
                }
            }
            int idx = match >= 0 ? match : oldestIdx;
            boolean isNewSlot = (camSlotRefs[idx] == null || camSlotRefs[idx].get() != cam);
            camSlotRefs[idx] = new WeakReference<>(cam);
            camSlotElapsed[idx] = now;
            camSlotNav[idx] = nav;
            if (isNewSlot) {
                camSlotFromAoqa[idx] = fromAoqa;
                camSlotActuallyMoved[idx] = false;
                camSlotChangedElapsed[idx] = now;
                camSlotLastLat[idx] = Double.NaN;
                camSlotLastLng[idx] = Double.NaN;
                camSlotLastZoom[idx] = Float.NaN;
                camSlotLastBearing[idx] = 0f;
                camSlotLastTilt[idx] = 0f;
            } else if (fromAoqa) {
                camSlotFromAoqa[idx] = true;
            }
        }
        MobileSpeedCameras.triggerInitialCamPollIfNeeded(900L);
    }

    static void flushForNavTransition(boolean enteringNav) {
        latestVerifiedCamPos = null;
        verifiedMapCameraRef = new WeakReference<>(null);
        cachedHomValid = false;
        cachedHomCamHash = 0;
        nativeGtsVerifiedCamHash = 0;
        nativeGtsOffsetX = 0;
        nativeGtsOffsetY = 0;
        lastSlotPollElapsed = 0L;
        readerChangedElapsed = 0L;
        bestCamSlotChangedElapsed = 0L;
        bestGenuineSlotMovedElapsed = 0L;
        lastRecentCamChangedElapsed = 0L;
        lastMeasuredScaleRatio = 1.0f;
        navPivotYFrac = 0.72f;
        synchronized (camSlotRefs) {
            for (int i = 0; i < MAX_CAM_SLOTS; i++) {
                camSlotActuallyMoved[i] = false;
                camSlotChangedElapsed[i] = 0L;
                camSlotLastLat[i] = Double.NaN;
                camSlotLastLng[i] = Double.NaN;
                camSlotLastZoom[i] = Float.NaN;
            }
        }
        for (int i = 0; i < recentCamPositions.length; i++) {
            recentCamPositions[i] = null;
            recentCamWrittenElapsed[i] = 0L;
        }
        lastLiveCamLat = Double.NaN;
        lastLiveCamLng = Double.NaN;
        lastLiveCamZoom = Float.NaN;
        lastLiveCamBearing = 0f;
        lastLiveCamTilt = 0f;
        lastLiveCamAtElapsed = 0L;
        if (!enteringNav) {
            navEndedAtElapsed = SystemClock.elapsedRealtime();
        }
    }

    static void registerCamPosMethodForTest(Class<?> camCls, Method getter) {
        if (camCls != null && getter != null) {
            getter.setAccessible(true);
            mapCamPosMethods.put(camCls, getter);
        }
    }

    static void resetForTest() {
        flushForNavTransition(false);
        navEndedAtElapsed = 0L;
        sharedCameraRef = new WeakReference<>(null);
        cameraReaderRef = new WeakReference<>(null);
        boundsConverterRef = new WeakReference<>(null);
        mapCameraRef = new WeakReference<>(null);
        readerLastLat = Double.NaN;
        readerLastLng = Double.NaN;
        readerLastZoom = Float.NaN;
        readerLastBearing = 0f;
        readerLastTilt = 0f;
        recentLastLat = Double.NaN;
        recentLastLng = Double.NaN;
        recentLastZoom = Float.NaN;
        recentLastBearing = 0f;
        recentLastTilt = 0f;
        synchronized (camSlotRefs) {
            for (int i = 0; i < MAX_CAM_SLOTS; i++) {
                camSlotRefs[i] = null;
                camSlotElapsed[i] = 0L;
                camSlotNav[i] = false;
                camSlotFromAoqa[i] = false;
                camSlotActuallyMoved[i] = false;
                camSlotChangedElapsed[i] = 0L;
                camSlotLastLat[i] = Double.NaN;
                camSlotLastLng[i] = Double.NaN;
                camSlotLastZoom[i] = Float.NaN;
                camSlotLastBearing[i] = 0f;
                camSlotLastTilt[i] = 0f;
            }
        }
    }

    private static List<Object> orderedCameraCandidates(boolean allowNavTagged) {
        List<Object> primary = new ArrayList<>(MAX_CAM_SLOTS + 3);
        List<Object> secondary = new ArrayList<>(MAX_CAM_SLOTS);
        long cutoff = navEndedAtElapsed;
        boolean nav = MobileSpeedCameras.isNavigatingSnapshot();
        synchronized (camSlotRefs) {
            int[] idxs = new int[MAX_CAM_SLOTS];
            for (int i = 0; i < MAX_CAM_SLOTS; i++) idxs[i] = i;
            // Rank slots by most recent true activity (touched by Maps or observed moving),
            // tie-breaking within 80ms by Laoqa primary camera and confirmed movement.
            for (int i = 0; i < MAX_CAM_SLOTS - 1; i++) {
                for (int j = i + 1; j < MAX_CAM_SLOTS; j++) {
                    int a = idxs[i], b = idxs[j];
                    long actA = Math.max(camSlotChangedElapsed[a], camSlotElapsed[a]);
                    long actB = Math.max(camSlotChangedElapsed[b], camSlotElapsed[b]);
                    boolean swap = false;
                    if (Math.abs(actB - actA) > 80L) {
                        swap = actB > actA;
                    } else if (camSlotFromAoqa[b] != camSlotFromAoqa[a]) {
                        swap = camSlotFromAoqa[b];
                    } else if (camSlotActuallyMoved[b] != camSlotActuallyMoved[a]) {
                        swap = camSlotActuallyMoved[b];
                    } else {
                        swap = actB > actA;
                    }
                    if (swap) {
                        idxs[i] = b;
                        idxs[j] = a;
                    }
                }
            }
            for (int k = 0; k < MAX_CAM_SLOTS; k++) {
                int idx = idxs[k];
                Object c = camSlotRefs[idx] != null ? camSlotRefs[idx].get() : null;
                if (c == null) continue;
                boolean staleNav = !nav && camSlotNav[idx] && cutoff > 0L && camSlotElapsed[idx] <= cutoff + 250L;
                if (staleNav) {
                    if (allowNavTagged) secondary.add(c);
                } else if (!primary.contains(c)) {
                    primary.add(c);
                }
            }
        }
        Object verified = verifiedMapCameraRef.get();
        if (verified != null && !primary.contains(verified) && !secondary.contains(verified)) {
            primary.add(verified);
        }
        Object direct = mapCameraRef.get();
        if (direct != null && !primary.contains(direct) && !secondary.contains(direct)) {
            primary.add(direct);
        }
        Object shared = sharedCameraRef.get();
        if (shared != null && !primary.contains(shared) && !secondary.contains(shared)) {
            secondary.add(shared);
        }
        primary.addAll(secondary);
        return primary;
    }

    private static List<Object> orderedCameraCandidatesForViewport(
            MobileSpeedCameras.MapViewport vp, boolean allowNavTagged, int maxScreenW) {
        List<Object> base = orderedCameraCandidates(allowNavTagged);
        if (vp == null || base.size() <= 1) return base;

        int n = base.size();
        final double[] scores = new double[n];
        final Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
            scores[i] = scoreCamMatch(base.get(i), vp, maxScreenW);
        }
        // Simple insertion sort (n <= ~9) so no lambda/comparator class is needed for D8
        for (int i = 1; i < n; i++) {
            int keyIdx = order[i];
            double keyScore = scores[keyIdx];
            int j = i - 1;
            while (j >= 0 && scores[order[j]] > keyScore) {
                order[j + 1] = order[j];
                j--;
            }
            order[j + 1] = keyIdx;
        }
        List<Object> sorted = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            sorted.add(base.get(order[i]));
        }
        return sorted;
    }

    private static Object resolveBoundsConverter() {
        Object conv = boundsConverterRef.get();
        if (conv != null) return conv;
        if (synthesizedBoundsBroken) return null;
        if (synthesizedBoundsConverter != null) return synthesizedBoundsConverter;
        if (boundsConverterInitTried) return null;
        boundsConverterInitTried = true;
        try {
            ClassLoader cl = null;
            Object sample = mapCameraRef.get();
            if (sample == null) sample = sharedCameraRef.get();
            if (sample == null) sample = cameraReaderRef.get();
            if (sample == null) sample = latestVerifiedCamPos;
            if (sample != null) cl = sample.getClass().getClassLoader();
            if (cl == null) return null;

            initDynamicSpecIfNeeded();
            Class<?> aoqaCls = Class.forName(specBoundsConvClass, false, cl);
            Object instance = null;
            try {
                Constructor<?>[] ctors = aoqaCls.getDeclaredConstructors();
                for (int i = 0; i < ctors.length; i++) {
                    Class<?>[] pts = ctors[i].getParameterTypes();
                    if (pts.length == 0) {
                        ctors[i].setAccessible(true);
                        instance = ctors[i].newInstance();
                        break;
                    } else if (pts.length == 1 && pts[0] == long.class) {
                        ctors[i].setAccessible(true);
                        instance = ctors[i].newInstance(Long.MAX_VALUE / 4L);
                        break;
                    }
                }
            } catch (Throwable ignored) {}

            if (instance == null) {
                Class<?> unsafeCls = Class.forName("sun.misc.Unsafe");
                Field theUnsafeField = unsafeCls.getDeclaredField("theUnsafe");
                theUnsafeField.setAccessible(true);
                Object unsafe = theUnsafeField.get(null);
                Method alloc = unsafeCls.getMethod("allocateInstance", Class.class);
                instance = alloc.invoke(unsafe, aoqaCls);
            }
            if (instance != null) {
                try {
                    Field fb = findDeclaredFieldRecursive(aoqaCls, specBoundsConvField);
                    if (fb == null && !"b".equals(specBoundsConvField)) {
                        fb = findDeclaredFieldRecursive(aoqaCls, "b");
                    }
                    if (fb != null && fb.getType() == long.class) {
                        fb.setAccessible(true);
                        fb.setLong(instance, Long.MAX_VALUE / 4L);
                    }
                } catch (Throwable ignored) {}
                synthesizedBoundsConverter = instance;
                return instance;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static double[] queryScreenProbeGeoWithCam(Object cam, Object conv, RectF probeRect) {
        if (cam == null || conv == null || probeRect == null || probeRect.isEmpty()) return null;
        try {
            Method m = boundsRectMethod;
            if (m == null) {
                for (Method cand : conv.getClass().getDeclaredMethods()) {
                    Class<?>[] pt = cand.getParameterTypes();
                    if (pt.length == 2 && pt[1] == RectF.class) {
                        cand.setAccessible(true);
                        m = cand;
                        boundsRectMethod = cand;
                        break;
                    }
                }
            }
            if (m == null || !m.getParameterTypes()[0].isInstance(cam)) return null;

            enterInternalCamQuery();
            Object bounds;
            try {
                bounds = m.invoke(conv, cam, probeRect);
            } finally {
                exitInternalCamQuery();
            }
            if (bounds == null) return null;

            initDynamicSpecIfNeeded();
            if (boundsSwField == null || boundsNeField == null) {
                Field fa = findDeclaredFieldRecursive(bounds.getClass(), specBoundsSwField);
                Field fb = findDeclaredFieldRecursive(bounds.getClass(), specBoundsNeField);
                if (fa == null) fa = bounds.getClass().getDeclaredField("a");
                if (fb == null) fb = bounds.getClass().getDeclaredField("b");
                fa.setAccessible(true);
                fb.setAccessible(true);
                boundsSwField = fa;
                boundsNeField = fb;
            }
            Object sw = boundsSwField.get(bounds);
            Object ne = boundsNeField.get(bounds);
            if (sw == null || ne == null) return null;

            if (boundsLatField == null || boundsLngField == null) {
                Field la = findDeclaredFieldRecursive(sw.getClass(), specLatLngLatField);
                Field lo = findDeclaredFieldRecursive(sw.getClass(), specLatLngLngField);
                if (la == null) la = sw.getClass().getDeclaredField("a");
                if (lo == null) lo = sw.getClass().getDeclaredField("b");
                la.setAccessible(true);
                lo.setAccessible(true);
                boundsLatField = la;
                boundsLngField = lo;
            }
            double latMin = boundsLatField.getDouble(sw);
            double lngMin = boundsLngField.getDouble(sw);
            double latMax = boundsLatField.getDouble(ne);
            double lngMax = boundsLngField.getDouble(ne);
            if (!isValidNonZeroLatLng(latMin, lngMin) || !isValidNonZeroLatLng(latMax, lngMax)) return null;
            if (latMax <= latMin || lngMax <= lngMin) return null;
            return new double[]{latMin, lngMin, latMax, lngMax};
        } catch (Throwable t) {
            if (conv == synthesizedBoundsConverter) {
                synthesizedBoundsBroken = true;
                synthesizedBoundsConverter = null;
            }
            return null;
        }
    }

    private static double mercatorYRad(double latDeg) {
        double clamped = Math.max(-85.0511, Math.min(85.0511, latDeg));
        return Math.log(Math.tan(Math.PI / 4.0 + Math.toRadians(clamped) * 0.5));
    }

    private static double normMercU(double lngDeg) {
        return (lngDeg + 180.0) / 360.0;
    }

    private static double normMercV(double latDeg) {
        double clamped = Math.max(-85.0511, Math.min(85.0511, latDeg));
        return 0.5 - Math.log(Math.tan(Math.PI / 4.0 + Math.toRadians(clamped) * 0.5)) / (2.0 * Math.PI);
    }

    static float lastMeasuredScaleRatio() {
        return lastMeasuredScaleRatio;
    }

    private static MobileSpeedCameras.MapViewport readCamViewportSafe(Object cam) {
        if (cam == null) return null;
        try {
            Method m = findCamPosMethodForClass(cam.getClass());
            if (m == null) return null;
            enterInternalCamQuery();
            Object pos;
            try {
                pos = m.invoke(cam);
            } finally {
                exitInternalCamQuery();
            }
            if (pos == null) return null;
            return extractViewportFromPos(pos, 1080, 2200, 2.625f, "camObj");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static double scoreCamMatch(Object cam, MobileSpeedCameras.MapViewport vp, int maxScreenW) {
        if (cam == null) return Double.MAX_VALUE;
        if (vp == null) return 0.0;
        MobileSpeedCameras.MapViewport camVp = readCamViewportSafe(cam);
        if (camVp == null) return 10_000.0;
        double dz = Math.abs(camVp.zoom - vp.zoom);
        double db = MobileSpeedCameras.angleDiff(camVp.bearing, vp.bearing);
        double dt = Math.abs(camVp.tilt - vp.tilt);
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(vp.lat)));
        double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, vp.zoom);
        double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
        double distM = MobileSpeedCameras.distMeters(camVp.lat, camVp.lng, vp.lat, vp.lng);
        double distPx = distM / Math.max(1e-4, mpp);
        return distPx + dz * 450.0 + db * 12.0 + dt * 10.0;
    }

    static float navPivotYFrac() {
        return MobileSpeedCameras.isNavigatingSnapshot() ? navPivotYFrac : 0.50f;
    }

    static boolean camMatchesViewport(Object cam, MobileSpeedCameras.MapViewport vp, int maxScreenW) {
        if (cam == null || vp == null) return true;
        MobileSpeedCameras.MapViewport camVp = readCamViewportSafe(cam);
        if (camVp == null) return true;
        boolean navTilted = MobileSpeedCameras.isNavigatingSnapshot() || vp.tilt >= 1.8f;
        if (Math.abs(camVp.zoom - vp.zoom) > (navTilted ? 0.65f : 0.35f)) return false;
        if (MobileSpeedCameras.angleDiff(camVp.bearing, vp.bearing) > (navTilted ? 22.0 : 8.0)) return false;
        if (Math.abs(camVp.tilt - vp.tilt) > (navTilted ? 14.0f : 6.0f)) return false;
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(vp.lat)));
        double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, vp.zoom);
        double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
        double distFrac = navTilted ? 0.30 : 0.14;
        double minDistM = navTilted ? 120.0 : 25.0;
        double maxDistM = Math.max(minDistM, Math.min(18_000.0, mpp * Math.max(400, maxScreenW) * distFrac));
        return MobileSpeedCameras.distMeters(camVp.lat, camVp.lng, vp.lat, vp.lng) <= maxDistM;
    }

    static boolean camWithinPass1Sanity(Object cam, MobileSpeedCameras.MapViewport vp, int maxScreenW) {
        if (cam == null) return false;
        if (vp == null) return true;
        MobileSpeedCameras.MapViewport camVp = readCamViewportSafe(cam);
        if (camVp == null) return true;
        boolean navTilted = MobileSpeedCameras.isNavigatingSnapshot() || vp.tilt >= 1.8f;
        if (Math.abs(camVp.zoom - vp.zoom) > (navTilted ? 0.70f : 0.38f)) return false;
        if (MobileSpeedCameras.angleDiff(camVp.bearing, vp.bearing) > (navTilted ? 24.0 : 10.0)) return false;
        if (Math.abs(camVp.tilt - vp.tilt) > (navTilted ? 14.0f : 7.0f)) return false;
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(vp.lat)));
        double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, Math.min(vp.zoom, camVp.zoom));
        double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
        double distFrac = navTilted ? 0.35 : 0.22;
        double minDistM = navTilted ? 150.0 : 40.0;
        double maxDistM = Math.max(minDistM, Math.min(22_000.0, mpp * Math.max(400, maxScreenW) * distFrac));
        return MobileSpeedCameras.distMeters(camVp.lat, camVp.lng, vp.lat, vp.lng) <= maxDistM;
    }

    private static synchronized void initNativeStgIfNeeded() {
        if (nativeStgInitTried) return;
        nativeStgInitTried = true;
        String stg = parseSpecValue(MobileSpeedCameras.cameraSpec(), "stg");
        if (stg.isEmpty()) return;
        String[] parts = stg.split(":");
        if (parts.length >= 2) {
            nativeStgMethodName = parts[1];
        }
    }

    private static List<Method> findNativeStgMethodsForClass(Class<?> cls) {
        if (cls == null) return Collections.emptyList();
        List<Method> cachedList = nativeStgMethodsByClass.get(cls);
        if (cachedList != null) return cachedList;
        if (nativeStgClassMisses.containsKey(cls)) return Collections.emptyList();

        initNativeStgIfNeeded();
        List<Method> preferred = new ArrayList<>(2);
        List<Method> others = new ArrayList<>(4);
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                Class<?> rt = m.getReturnType();
                if (!isLatLngOrPointType(rt)) continue;
                Class<?>[] pt = m.getParameterTypes();
                boolean validParams = (pt.length == 1 && (pt[0] == PointF.class || pt[0] == Point.class))
                        || (pt.length == 2 && pt[0] == float.class && pt[1] == float.class)
                        || (pt.length == 3 && pt[0] == float.class && pt[1] == float.class && pt[2] == boolean.class)
                        || (pt.length == 2 && pt[0] == int.class && pt[1] == int.class);
                if (!validParams) continue;
                m.setAccessible(true);
                if (!nativeStgMethodName.isEmpty() && m.getName().equals(nativeStgMethodName)) {
                    preferred.add(m);
                } else {
                    others.add(m);
                }
            }
            cur = cur.getSuperclass();
        }
        preferred.addAll(others);
        if (preferred.isEmpty()) {
            nativeStgClassMisses.put(cls, Boolean.TRUE);
            return Collections.emptyList();
        }
        List<Method> unmod = Collections.unmodifiableList(preferred);
        nativeStgMethodsByClass.put(cls, unmod);
        return unmod;
    }

    private static double[] queryScreenPointViaStg(Object cam, float sx, float sy) {
        if (cam == null) return null;
        List<Method> methods = findNativeStgMethodsForClass(cam.getClass());
        for (int i = 0; i < methods.size(); i++) {
            Method m = methods.get(i);
            enterInternalCamQuery();
            try {
                Class<?>[] pt = m.getParameterTypes();
                Object res;
                if (pt.length == 1 && pt[0] == PointF.class) {
                    res = m.invoke(cam, new PointF(sx, sy));
                } else if (pt.length == 1 && pt[0] == Point.class) {
                    res = m.invoke(cam, new Point(Math.round(sx), Math.round(sy)));
                } else if (pt.length == 2 && pt[0] == float.class) {
                    res = m.invoke(cam, sx, sy);
                } else if (pt.length == 3 && pt[0] == float.class && pt[2] == boolean.class) {
                    res = m.invoke(cam, sx, sy, Boolean.FALSE);
                } else {
                    res = m.invoke(cam, Math.round(sx), Math.round(sy));
                }
                double[] ll = extractLatLngFromAnyObject(res);
                if (ll != null && Math.abs(ll[0]) <= 85.0511) {
                    return ll;
                }
            } catch (Throwable ignored) {
            } finally {
                exitInternalCamQuery();
            }
        }
        return null;
    }

    private static double[] probeSmallBoxWithCam(Object cam, Object conv, float sx, float sy, float halfBoxPx) {
        double[] stgPt = queryScreenPointViaStg(cam, sx, sy);
        if (stgPt != null) return stgPt;
        if (conv != null) {
            double[] box = queryScreenProbeGeoWithCam(
                    cam, conv, new RectF(sx - halfBoxPx, sy - halfBoxPx, sx + halfBoxPx, sy + halfBoxPx));
            if (box != null) {
                return new double[]{(box[0] + box[2]) * 0.5, (box[1] + box[3]) * 0.5};
            }
        }
        return null;
    }

    private static double[] queryScreenBoxViaStgOrConv(Object cam, Object conv, RectF rect) {
        if (conv != null) {
            double[] box = queryScreenProbeGeoWithCam(cam, conv, rect);
            if (box != null) return box;
        }
        double[] sw = queryScreenPointViaStg(cam, rect.left, rect.bottom);
        double[] ne = queryScreenPointViaStg(cam, rect.right, rect.top);
        if (sw != null && ne != null && ne[0] > sw[0] && ne[1] > sw[1]) {
            return new double[]{sw[0], sw[1], ne[0], ne[1]};
        }
        return null;
    }

    private static double[] getCamBoundsSafe(Object cam) {
        if (cam == null) return null;
        try {
            initDynamicSpecIfNeeded();
            Class<?> cls = cam.getClass();
            Method bm = mapCamBoundsMethods.get(cls);
            if (bm == null) {
                Class<?> cur = cls;
                while (cur != null && cur != Object.class && bm == null) {
                    for (Method m : cur.getDeclaredMethods()) {
                        if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                                && m.getParameterTypes().length == 0
                                && specBoundsClass.equals(m.getReturnType().getName())) {
                            m.setAccessible(true);
                            bm = m;
                            mapCamBoundsMethods.put(cls, m);
                            break;
                        }
                    }
                    cur = cur.getSuperclass();
                }
            }
            if (bm == null) return null;
            enterInternalCamQuery();
            Object bounds;
            try {
                bounds = bm.invoke(cam);
            } finally {
                exitInternalCamQuery();
            }
            if (bounds == null) return null;
            if (boundsSwField == null || boundsNeField == null) {
                Field fa = findDeclaredFieldRecursive(bounds.getClass(), specBoundsSwField);
                Field fb = findDeclaredFieldRecursive(bounds.getClass(), specBoundsNeField);
                if (fa == null) fa = bounds.getClass().getDeclaredField("a");
                if (fb == null) fb = bounds.getClass().getDeclaredField("b");
                fa.setAccessible(true);
                fb.setAccessible(true);
                boundsSwField = fa;
                boundsNeField = fb;
            }
            Object sw = boundsSwField.get(bounds);
            Object ne = boundsNeField.get(bounds);
            if (sw == null || ne == null) return null;
            if (boundsLatField == null || boundsLngField == null) {
                Field la = findDeclaredFieldRecursive(sw.getClass(), specLatLngLatField);
                Field lo = findDeclaredFieldRecursive(sw.getClass(), specLatLngLngField);
                if (la == null) la = sw.getClass().getDeclaredField("a");
                if (lo == null) lo = sw.getClass().getDeclaredField("b");
                la.setAccessible(true);
                lo.setAccessible(true);
                boundsLatField = la;
                boundsLngField = lo;
            }
            double swLat = boundsLatField.getDouble(sw);
            double swLng = boundsLngField.getDouble(sw);
            double neLat = boundsLatField.getDouble(ne);
            double neLng = boundsLngField.getDouble(ne);
            if (isValidNonZeroLatLng(swLat, swLng) && isValidNonZeroLatLng(neLat, neLng) && neLat > swLat) {
                return new double[]{swLat, swLng, neLat, neLng};
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void resolveCamLocalOffset(Object cam, Object conv, Method gts,
                                              Rect mapBoundsPx, boolean tilted, int[] outOff) {
        outOff[0] = 0;
        outOff[1] = 0;
        if (cam == null || mapBoundsPx == null) return;
        if (mapBoundsPx.left == 0 && mapBoundsPx.top == 0) return;

        int mw = mapBoundsPx.width();
        int mh = mapBoundsPx.height();
        if (mw <= 0 || mh <= 0) return;

        boolean isLocal = true;
        double[] bds = !tilted ? getCamBoundsSafe(cam) : null;
        if (bds != null) {
            boolean decided = false;
            if (gts != null) {
                float[] tlPt = new float[2];
                float[] brPt = new float[2];
                try {
                    if (invokeNativeGts(cam, gts, bds[2], bds[1], tlPt)
                            && invokeNativeGts(cam, gts, bds[0], bds[3], brPt)) {
                        float errLocal = Math.abs(tlPt[0]) + Math.abs(tlPt[1])
                                + Math.abs(brPt[0] - mw) + Math.abs(brPt[1] - mh);
                        float errWin = Math.abs(tlPt[0] - mapBoundsPx.left) + Math.abs(tlPt[1] - mapBoundsPx.top)
                                + Math.abs(brPt[0] - mapBoundsPx.right) + Math.abs(brPt[1] - mapBoundsPx.bottom);
                        if (Math.abs(errLocal - errWin) >= 6.0f) {
                            isLocal = errLocal < errWin;
                            decided = true;
                        }
                    }
                } catch (Throwable ignored) {}
            }
            if (!decided) {
                double[] pLocalTop = probeSmallBoxWithCam(cam, conv, mw * 0.5f, 6f, 4f);
                double[] pWinTop = probeSmallBoxWithCam(cam, conv, mapBoundsPx.exactCenterX(), mapBoundsPx.top + 6f, 4f);
                if (pLocalTop != null && pWinTop != null) {
                    double dLocal = Math.abs(pLocalTop[0] - bds[2]);
                    double dWin = Math.abs(pWinTop[0] - bds[2]);
                    if (Math.abs(dLocal - dWin) > 1e-6) {
                        isLocal = dLocal < dWin;
                    }
                }
            }
        }

        if (isLocal) {
            outOff[0] = mapBoundsPx.left;
            outOff[1] = mapBoundsPx.top;
        }
    }

    static boolean queryVerifiedScreenGeoBox(Rect mapBoundsPx, MobileSpeedCameras.MapViewport vp,
                                             RectF probeRectOut, double[] geoOut) {
        if (mapBoundsPx == null || probeRectOut == null || geoOut == null || geoOut.length < 4) return false;
        int mw = mapBoundsPx.width(), mh = mapBoundsPx.height();
        if (mw < 120 || mh < 120) return false;
        Object conv = resolveBoundsConverter();

        float mx = mapBoundsPx.exactCenterX();
        float my = mapBoundsPx.exactCenterY();
        float pw = Math.max(48f, mw * 0.16f);
        float ph = Math.max(48f, mh * 0.16f);
        int[] off = new int[2];

        boolean allowStaleNav = (SystemClock.elapsedRealtime() - navEndedAtElapsed) > 1_200L;
        List<Object> cams = orderedCameraCandidatesForViewport(vp, allowStaleNav, mw);
        for (int i = 0; i < cams.size(); i++) {
            Object cam = cams.get(i);
            if (!camMatchesViewport(cam, vp, mw)) continue;

            resolveCamLocalOffset(cam, conv, null, mapBoundsPx, vp != null && vp.tilt >= 1.5f, off);
            float lmx = mx - off[0];
            float lmy = my - off[1];
            RectF rSmall = new RectF(lmx - pw * 0.5f, lmy - ph * 0.5f, lmx + pw * 0.5f, lmy + ph * 0.5f);
            RectF rLarge = new RectF(lmx - pw, lmy - ph, lmx + pw, lmy + ph);

            double[] gSmall = queryScreenBoxViaStgOrConv(cam, conv, rSmall);
            if (gSmall == null) continue;
            double[] gLarge = queryScreenBoxViaStgOrConv(cam, conv, rLarge);
            if (gLarge == null) continue;

            double dLngSmall = gSmall[3] - gSmall[1];
            double dLngLarge = gLarge[3] - gLarge[1];
            double dMercSmall = mercatorYRad(gSmall[2]) - mercatorYRad(gSmall[0]);
            double dMercLarge = mercatorYRad(gLarge[2]) - mercatorYRad(gLarge[0]);
            if (dLngSmall <= 1e-8 || dMercSmall <= 1e-8 || dLngLarge <= 1e-8 || dMercLarge <= 1e-8) continue;

            double rLng = dLngLarge / dLngSmall;
            double rMerc = dMercLarge / dMercSmall;
            if (rLng < 1.88 || rLng > 2.12 || rMerc < 1.88 || rMerc > 2.12) {
                continue;
            }

            if (vp != null) {
                MobileSpeedCameras.MapViewport camVp = readCamViewportSafe(cam);
                MobileSpeedCameras.MapViewport refVp = camVp != null ? camVp : vp;
                boolean flat = Math.min(refVp.bearing, 360f - refVp.bearing) < 1.5f && refVp.tilt < 1.5f;
                if (flat) {
                    float dens = vp.density > 0f ? vp.density : 2.625f;
                    double expectedWorldPx = 256.0 * dens * Math.pow(2.0, refVp.zoom);
                    double probeWorldPx = (pw / dLngSmall) * 360.0;
                    double scaleRatio = probeWorldPx / expectedWorldPx;
                    if (scaleRatio < 0.42 || scaleRatio > 2.35) {
                        continue;
                    }
                    lastMeasuredScaleRatio = (float) scaleRatio;
                }
                double mMinLarge = mercatorYRad(gLarge[0]);
                double vpx = off[0] + rLarge.left + (refVp.lng - gLarge[1]) / dLngLarge * rLarge.width();
                double vpy = off[1] + rLarge.bottom - (mercatorYRad(refVp.lat) - mMinLarge) / dMercLarge * rLarge.height();
                if (vpx < mapBoundsPx.left + mw * 0.08f || vpx > mapBoundsPx.right - mw * 0.08f
                        || vpy < mapBoundsPx.top + mh * 0.06f || vpy > mapBoundsPx.bottom - mh * 0.06f) {
                    continue;
                }
            }

            verifiedMapCameraRef = new WeakReference<>(cam);
            probeRectOut.set(rLarge.left + off[0], rLarge.top + off[1], rLarge.right + off[0], rLarge.bottom + off[1]);
            geoOut[0] = gLarge[0];
            geoOut[1] = gLarge[1];
            geoOut[2] = gLarge[2];
            geoOut[3] = gLarge[3];
            return true;
        }
        return false;
    }

    static boolean queryVerifiedAffineGeoTransform(Rect mapBoundsPx, MobileSpeedCameras.MapViewport vp, double[] outParams) {
        if (mapBoundsPx == null || vp == null || outParams == null || outParams.length < 9) return false;
        if (vp.tilt >= 2.0f) return false;
        int mw = mapBoundsPx.width(), mh = mapBoundsPx.height();
        if (mw < 140 || mh < 140) return false;
        Object conv = resolveBoundsConverter();

        float cx = mapBoundsPx.exactCenterX();
        float cy = mapBoundsPx.exactCenterY();
        float hb = Math.max(8f, Math.min(14f, mw * 0.012f));
        float step = Math.max(72f, Math.min(mw, mh) * 0.16f);
        float dens = vp.density > 0f ? vp.density : 2.625f;
        int[] off = new int[2];

        boolean allowStaleNav = (SystemClock.elapsedRealtime() - navEndedAtElapsed) > 1_200L;
        List<Object> cams = orderedCameraCandidatesForViewport(vp, allowStaleNav, mw);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < cams.size(); i++) {
                Object cam = cams.get(i);
                if (pass == 0 && !camMatchesViewport(cam, vp, mw)) continue;
                if (pass == 1 && (camMatchesViewport(cam, vp, mw) || !camWithinPass1Sanity(cam, vp, mw))) continue;

                MobileSpeedCameras.MapViewport camVp = readCamViewportSafe(cam);
                MobileSpeedCameras.MapViewport refVp = camVp != null ? camVp : vp;
                if (refVp.tilt >= 2.0f) continue;

                resolveCamLocalOffset(cam, conv, null, mapBoundsPx, false, off);
                float lcx = cx - off[0];
                float lcy = cy - off[1];

                double[] pC = probeSmallBoxWithCam(cam, conv, lcx, lcy, hb);
                if (pC == null) continue;
                double[] pX = probeSmallBoxWithCam(cam, conv, lcx + step, lcy, hb);
                if (pX == null) continue;
                double[] pY = probeSmallBoxWithCam(cam, conv, lcx, lcy + step, hb);
                if (pY == null) continue;
                double[] pM = probeSmallBoxWithCam(cam, conv, lcx + step * 0.5f, lcy + step * 0.5f, hb);
                if (pM == null) continue;

                double uC = normMercU(pC[1]);
                double vC = normMercV(pC[0]);
                double uX = normMercU(pX[1]);
                double vX = normMercV(pX[0]);
                double uY = normMercU(pY[1]);
                double vY = normMercV(pY[0]);
                double uM = normMercU(pM[1]);
                double vM = normMercV(pM[0]);

                double dUx = uX - uC;
                if (dUx > 0.5) dUx -= 1.0; else if (dUx < -0.5) dUx += 1.0;
                double dVx = vX - vC;

                double dUy = uY - uC;
                if (dUy > 0.5) dUy -= 1.0; else if (dUy < -0.5) dUy += 1.0;
                double dVy = vY - vC;

                double magX = Math.hypot(dUx, dVx);
                double magY = Math.hypot(dUy, dVy);
                if (magX < 1e-10 || magY < 1e-10) continue;

                double isoRatio = magX / magY;
                if (isoRatio < 0.90 || isoRatio > 1.11) continue;

                double orthoDot = Math.abs((dUx * dUy + dVx * dVy) / (magX * magY));
                if (orthoDot > 0.14) continue;

                double expectedWorldPx = 256.0 * dens * Math.pow(2.0, refVp.zoom);
                double measuredWorldPx = step / magX;
                double scaleRatio = measuredWorldPx / expectedWorldPx;
                if (scaleRatio < 0.42 || scaleRatio > 2.35) continue;

                double expCos = Math.cos(Math.toRadians(refVp.bearing));
                double expSin = Math.sin(Math.toRadians(refVp.bearing));
                double brgDot = (dUx / magX) * expCos + (dVx / magX) * expSin;
                if (brgDot < 0.85) continue;

                double a = dUx / step;
                double b = dUy / step;
                double c = dVx / step;
                double d = dVy / step;
                double det = a * d - b * c;
                if (Math.abs(det) < 1e-18) continue;

                double invA = d / det;
                double invB = -b / det;
                double invC = -c / det;
                double invD = a / det;

                double predUm = uC + 0.5 * dUx + 0.5 * dUy;
                double predVm = vC + 0.5 * dVx + 0.5 * dVy;
                double errU = predUm - uM;
                if (errU > 0.5) errU -= 1.0; else if (errU < -0.5) errU += 1.0;
                double errV = predVm - vM;
                double errPx = Math.hypot(invA * errU + invB * errV, invC * errU + invD * errV);
                if (errPx > 4.0) continue;

                double duVp = normMercU(refVp.lng) - uC;
                if (duVp > 0.5) duVp -= 1.0; else if (duVp < -0.5) duVp += 1.0;
                double dvVp = normMercV(refVp.lat) - vC;
                double vpx = cx + invA * duVp + invB * dvVp;
                double vpy = cy + invC * duVp + invD * dvVp;
                if (vpx < mapBoundsPx.left + mw * 0.08f || vpx > mapBoundsPx.right - mw * 0.08f
                        || vpy < mapBoundsPx.top + mh * 0.06f || vpy > mapBoundsPx.bottom - mh * 0.06f) {
                    continue;
                }
                if (camVp != null) {
                    double duLive = normMercU(vp.lng) - uC;
                    if (duLive > 0.5) duLive -= 1.0; else if (duLive < -0.5) duLive += 1.0;
                    double dvLive = normMercV(vp.lat) - vC;
                    double liveX = cx + invA * duLive + invB * dvLive;
                    double liveY = cy + invC * duLive + invD * dvLive;
                    if (liveX < mapBoundsPx.left - mw * 0.25f || liveX > mapBoundsPx.right + mw * 0.25f
                            || liveY < mapBoundsPx.top - mh * 0.25f || liveY > mapBoundsPx.bottom + mh * 0.25f) {
                        continue;
                    }
                }

                verifiedMapCameraRef = new WeakReference<>(cam);
                if (refVp.tilt < 1.5f) {
                    lastMeasuredScaleRatio = (float) scaleRatio;
                }
                outParams[0] = cx;
                outParams[1] = cy;
                outParams[2] = uC;
                outParams[3] = vC;
                outParams[4] = invA;
                outParams[5] = invB;
                outParams[6] = invC;
                outParams[7] = invD;
                outParams[8] = scaleRatio;
                return true;
            }
        }
        return false;
    }

    static double[] queryCenterPointGeo(Rect mapBoundsPx, float boxPx, MobileSpeedCameras.MapViewport vp) {
        if (mapBoundsPx == null || mapBoundsPx.width() <= 0 || mapBoundsPx.height() <= 0) return null;
        Object conv = resolveBoundsConverter();
        float halfBox = Math.max(6f, boxPx * 0.5f);
        float cx = mapBoundsPx.exactCenterX();
        float cy = mapBoundsPx.exactCenterY();
        int[] off = new int[2];
        double maxDistM = 4_500.0;
        int screenW = Math.max(400, mapBoundsPx.width());
        if (vp != null) {
            screenW = Math.max(400, vp.widthPx);
            double cosLat = Math.max(0.25, Math.cos(Math.toRadians(vp.lat)));
            double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, vp.zoom);
            double metersPerPx = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
            double maxDimPx = Math.max(320, Math.max(vp.widthPx, vp.heightPx));
            maxDistM = Math.max(35.0, Math.min(8_000.0, maxDimPx * metersPerPx * 0.42));
        }

        Object preferred = verifiedMapCameraRef.get();
        if (preferred != null && camMatchesViewport(preferred, vp, screenW)) {
            resolveCamLocalOffset(preferred, conv, null, mapBoundsPx, vp != null && vp.tilt >= 1.5f, off);
            double[] p = probeSmallBoxWithCam(preferred, conv, cx - off[0], cy - off[1], halfBox);
            if (p != null && (vp == null || MobileSpeedCameras.distMeters(p[0], p[1], vp.lat, vp.lng) <= maxDistM)) {
                return new double[]{p[0], p[1], p[0], p[1]};
            }
        }
        List<Object> cams = orderedCameraCandidatesForViewport(vp, true, screenW);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < cams.size(); i++) {
                Object cam = cams.get(i);
                if (pass == 0 && !camMatchesViewport(cam, vp, screenW)) continue;
                if (pass == 1 && (camMatchesViewport(cam, vp, screenW) || !camWithinPass1Sanity(cam, vp, screenW))) continue;
                resolveCamLocalOffset(cam, conv, null, mapBoundsPx, vp != null && vp.tilt >= 1.5f, off);
                double[] p = probeSmallBoxWithCam(cam, conv, cx - off[0], cy - off[1], halfBox);
                if (p != null && (vp == null || MobileSpeedCameras.distMeters(p[0], p[1], vp.lat, vp.lng) <= maxDistM)) {
                    return new double[]{p[0], p[1], p[0], p[1]};
                }
            }
        }
        return null;
    }

    static double[] queryCenterPointGeo(float cx, float cy, float boxPx, MobileSpeedCameras.MapViewport vp) {
        return queryCenterPointGeo(new Rect(0, 0, Math.round(cx * 2f), Math.round(cy * 2f)), boxPx, vp);
    }

    private static boolean verifyCoordInstance(Object inst) {
        if (inst == null) return false;
        double[] ll = extractLatLngFromAnyObject(inst);
        return ll != null && Math.abs(ll[0] - 52.5200) < 0.002 && Math.abs(ll[1] - 13.4050) < 0.002;
    }

    private static void bindVerifiedCoordType(ClassLoader cl, String clsName, boolean isPoint) {
        try {
            Class<?> paramCls = Class.forName(clsName, false, cl);
            Constructor<?> foundCtor = null;
            Method foundFactory = null;
            try {
                Constructor<?> c = paramCls.getDeclaredConstructor(double.class, double.class);
                c.setAccessible(true);
                if (verifyCoordInstance(c.newInstance(52.5200, 13.4050))) {
                    foundCtor = c;
                }
            } catch (Throwable ignored) {}
            if (foundCtor == null) {
                for (Method fm : paramCls.getDeclaredMethods()) {
                    if (java.lang.reflect.Modifier.isStatic(fm.getModifiers())
                            && fm.getReturnType() == paramCls
                            && fm.getParameterTypes().length == 2
                            && fm.getParameterTypes()[0] == double.class
                            && fm.getParameterTypes()[1] == double.class) {
                        try {
                            fm.setAccessible(true);
                            if (verifyCoordInstance(fm.invoke(null, 52.5200, 13.4050))) {
                                foundFactory = fm;
                                break;
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            }
            if (foundCtor != null || foundFactory != null) {
                if (isPoint) {
                    nativeGtsPointClass = paramCls;
                    nativeGtsPointCtor = foundCtor;
                    nativeGtsPointFactory = foundFactory;
                } else {
                    nativeGtsLatLngClass = paramCls;
                    nativeGtsLatLngCtor = foundCtor;
                    nativeGtsLatLngFactory = foundFactory;
                }
            }
        } catch (Throwable ignored) {}
    }

    private static synchronized void initNativeGeoCoordIfNeeded(ClassLoader cl) {
        if (nativeGtsCoordInitTried || cl == null) return;
        nativeGtsCoordInitTried = true;
        initDynamicSpecIfNeeded();
        String gts = parseSpecValue(MobileSpeedCameras.cameraSpec(), "gts");
        if (!gts.isEmpty()) {
            String[] parts = gts.split(":");
            if (parts.length >= 2) {
                nativeGtsMethodName = parts[1];
            }
            if (parts.length >= 3) {
                String paramDesc = parts[2];
                String paramClsName = paramDesc.startsWith("L") && paramDesc.endsWith(";")
                        ? paramDesc.substring(1, paramDesc.length() - 1).replace('/', '.')
                        : paramDesc;
                if (!specLatLngClass.equals(paramClsName) && !specPointClass.equals(paramClsName)) {
                    bindVerifiedCoordType(cl, paramClsName, false);
                }
            }
        }
        if (nativeGtsLatLngClass == null) {
            bindVerifiedCoordType(cl, specLatLngClass, false);
        }
        if (nativeGtsPointClass == null && !specPointClass.isEmpty()) {
            bindVerifiedCoordType(cl, specPointClass, true);
        }
    }

    private static boolean isSupportedCoordParamClass(Class<?> c) {
        return (nativeGtsLatLngClass != null && c == nativeGtsLatLngClass)
                || (nativeGtsPointClass != null && c == nativeGtsPointClass);
    }

    private static List<Method> findAllNativeGtsMethodsForClass(Class<?> cls) {
        if (cls == null) return Collections.emptyList();
        List<Method> cachedAll = nativeGtsAllMethodsByClass.get(cls);
        if (cachedAll != null) return cachedAll;
        if (nativeGtsClassMisses.containsKey(cls)) return Collections.emptyList();

        if (!nativeGtsCoordInitTried) {
            initNativeGeoCoordIfNeeded(cls.getClassLoader());
        }
        if (nativeGtsLatLngClass == null && nativeGtsPointClass == null) {
            nativeGtsClassMisses.put(cls, Boolean.TRUE);
            return Collections.emptyList();
        }

        List<Method> preferred = new ArrayList<>(2);
        List<Method> others = new ArrayList<>(6);
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] pt = m.getParameterTypes();
                Class<?> rt = m.getReturnType();
                boolean valid1 = pt.length == 1
                        && isSupportedCoordParamClass(pt[0])
                        && (rt == PointF.class || rt == Point.class || rt == float[].class);
                boolean valid2 = pt.length == 2
                        && isSupportedCoordParamClass(pt[0])
                        && (pt[1] == PointF.class || pt[1] == Point.class || pt[1] == float[].class)
                        && (rt == boolean.class || rt == void.class);
                if (!valid1 && !valid2) continue;
                m.setAccessible(true);
                if (!nativeGtsMethodName.isEmpty() && m.getName().equals(nativeGtsMethodName)) {
                    preferred.add(m);
                } else {
                    others.add(m);
                }
            }
            cur = cur.getSuperclass();
        }
        preferred.addAll(others);
        if (preferred.isEmpty()) {
            nativeGtsClassMisses.put(cls, Boolean.TRUE);
            return Collections.emptyList();
        }
        List<Method> unmod = Collections.unmodifiableList(preferred);
        nativeGtsAllMethodsByClass.put(cls, unmod);
        return unmod;
    }

    private static Method findNativeGtsMethodForClass(Class<?> cls) {
        if (cls == null) return null;
        Method cachedM = nativeGtsMethodsByClass.get(cls);
        if (cachedM != null) return cachedM;
        List<Method> all = findAllNativeGtsMethodsForClass(cls);
        if (all.isEmpty()) return null;
        return all.get(0);
    }

    private static Object makeNativeCoordForClass(Class<?> paramCls, double lat, double lng) throws Exception {
        if (paramCls == nativeGtsLatLngClass) {
            if (nativeGtsLatLngCtor != null) return nativeGtsLatLngCtor.newInstance(lat, lng);
            if (nativeGtsLatLngFactory != null) return nativeGtsLatLngFactory.invoke(null, lat, lng);
        }
        if (paramCls == nativeGtsPointClass) {
            if (nativeGtsPointCtor != null) return nativeGtsPointCtor.newInstance(lat, lng);
            if (nativeGtsPointFactory != null) return nativeGtsPointFactory.invoke(null, lat, lng);
        }
        return null;
    }

    private static boolean extractScreenXY(Object res, float[] outXY) {
        if (res instanceof PointF) {
            PointF pf = (PointF) res;
            outXY[0] = pf.x;
            outXY[1] = pf.y;
            return !Float.isNaN(pf.x) && !Float.isNaN(pf.y) && !Float.isInfinite(pf.x) && !Float.isInfinite(pf.y);
        }
        if (res instanceof Point) {
            Point p = (Point) res;
            outXY[0] = p.x;
            outXY[1] = p.y;
            return true;
        }
        if (res instanceof float[]) {
            float[] f = (float[]) res;
            if (f.length >= 2 && !Float.isNaN(f[0]) && !Float.isNaN(f[1]) && !Float.isInfinite(f[0]) && !Float.isInfinite(f[1])) {
                outXY[0] = f[0];
                outXY[1] = f[1];
                return true;
            }
        }
        return false;
    }

    private static boolean invokeNativeGts(Object cam, Method gts, double lat, double lng, float[] outXY) throws Exception {
        Class<?>[] pt = gts.getParameterTypes();
        Object arg0 = makeNativeCoordForClass(pt[0], lat, lng);
        if (arg0 == null) return false;
        enterInternalCamQuery();
        try {
            if (pt.length == 1) {
                return extractScreenXY(gts.invoke(cam, arg0), outXY);
            }
            if (pt.length == 2) {
                Object outBuf;
                if (pt[1] == PointF.class) outBuf = new PointF();
                else if (pt[1] == Point.class) outBuf = new Point();
                else if (pt[1] == float[].class) outBuf = new float[4];
                else return false;
                Object ret = gts.invoke(cam, arg0, outBuf);
                if (gts.getReturnType() == boolean.class && Boolean.FALSE.equals(ret)) {
                    return false;
                }
                return extractScreenXY(outBuf, outXY);
            }
            return false;
        } finally {
            exitInternalCamQuery();
        }
    }

    static Object resolveNativeProjector(MobileSpeedCameras.MapViewport vp, Rect mapBoundsPx) {
        if (vp == null || mapBoundsPx == null) return null;
        if ("debugSim".equals(vp.source) || "gpsNav".equals(vp.source)) return null;
        int mw = mapBoundsPx.width(), mh = mapBoundsPx.height();
        if (mw < 120 || mh < 120) return null;

        boolean nav = MobileSpeedCameras.isNavigatingSnapshot();
        boolean allowStaleNav = nav || (SystemClock.elapsedRealtime() - navEndedAtElapsed) > 1_200L;
        List<Object> cams = orderedCameraCandidatesForViewport(vp, allowStaleNav, mw);
        if (cams.isEmpty()) return null;

        Object conv = resolveBoundsConverter();
        float[] p0 = new float[2];
        float[] p1 = new float[2];
        float[] p2 = new float[2];
        int[] off = new int[2];

        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < cams.size(); i++) {
                Object cam = cams.get(i);
                if (cam == null) continue;
                if (pass == 0 && !camMatchesViewport(cam, vp, mw)) continue;
                if (pass == 1 && (camMatchesViewport(cam, vp, mw) || !camWithinPass1Sanity(cam, vp, mw))) continue;
                List<Method> gtsCandidates = findAllNativeGtsMethodsForClass(cam.getClass());
                if (gtsCandidates.isEmpty()) continue;

                MobileSpeedCameras.MapViewport camVp = readCamViewportSafe(cam);
                MobileSpeedCameras.MapViewport refVp = camVp != null ? camVp : vp;
                boolean tiltedNav = nav || refVp.tilt > 2.0f || vp.tilt > 2.0f;

                double cosLat = Math.max(0.25, Math.cos(Math.toRadians(refVp.lat)));
                double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, refVp.zoom);
                double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
                double dLngStep = Math.max(1e-5, 80.0 / worldPx * 360.0);
                double dLatStep = dLngStep * cosLat;
                double expCos = Math.cos(Math.toRadians(refVp.bearing));
                double expSin = -Math.sin(Math.toRadians(refVp.bearing));

                float minX = mapBoundsPx.left + mw * 0.08f;
                float maxX = mapBoundsPx.right - mw * 0.08f;
                float minY = mapBoundsPx.top + mh * 0.06f;
                float maxY = mapBoundsPx.bottom - mh * 0.06f;
                double minRatio = tiltedNav ? 0.30 : 0.42;
                double maxRatio = tiltedNav ? 2.45 : 2.35;
                double minDot = tiltedNav ? 0.72 : 0.90;

                for (int mIdx = 0; mIdx < gtsCandidates.size(); mIdx++) {
                    Method gts = gtsCandidates.get(mIdx);
                    try {
                        if (!invokeNativeGts(cam, gts, refVp.lat, refVp.lng, p0)) continue;
                        if (!invokeNativeGts(cam, gts, refVp.lat, refVp.lng + dLngStep, p1)) continue;

                        double dx = p1[0] - p0[0];
                        double dy = p1[1] - p0[1];
                        double distPx = Math.hypot(dx, dy);
                        if (distPx < 4.5) continue;
                        double expectedPx = (dLngStep / 360.0) * worldPx;
                        double ratio = distPx / Math.max(1.0, expectedPx);
                        if (ratio < minRatio || ratio > maxRatio) continue;

                        double dot = (dx / distPx) * expCos + (dy / distPx) * expSin;
                        if (dot < minDot) continue;

                        if (!tiltedNav) {
                            if (!invokeNativeGts(cam, gts, refVp.lat + dLatStep, refVp.lng, p2)) continue;
                            double dx2 = p2[0] - p0[0];
                            double dy2 = p2[1] - p0[1];
                            double distPx2 = Math.hypot(dx2, dy2);
                            if (distPx2 < 4.5) continue;
                            double iso = distPx / distPx2;
                            if (iso < 0.86 || iso > 1.16) continue;
                            double ortho = Math.abs((dx * dx2 + dy * dy2) / (distPx * distPx2));
                            if (ortho > 0.16) continue;
                        }

                        resolveCamLocalOffset(cam, conv, gts, mapBoundsPx, tiltedNav, off);
                        int offX = off[0];
                        int offY = off[1];

                        float gx = p0[0] + offX;
                        float gy = p0[1] + offY;
                        if (gx < minX || gx > maxX || gy < minY || gy > maxY) {
                            continue;
                        }
                        if (camVp != null && invokeNativeGts(cam, gts, vp.lat, vp.lng, p2)) {
                            float lvx = p2[0] + offX;
                            float lvy = p2[1] + offY;
                            if (lvx < mapBoundsPx.left - mw * 0.25f || lvx > mapBoundsPx.right + mw * 0.25f
                                    || lvy < mapBoundsPx.top - mh * 0.25f || lvy > mapBoundsPx.bottom + mh * 0.30f) {
                                continue;
                            }
                        }

                        double[] invRaw = queryScreenPointViaStg(cam, p0[0], p0[1]);
                        double[] invWin = (offX != 0 || offY != 0) ? queryScreenPointViaStg(cam, gx, gy) : null;
                        if (invRaw != null || invWin != null) {
                            double errRaw = invRaw != null
                                    ? Math.min(
                                        MobileSpeedCameras.distMeters(invRaw[0], invRaw[1], vp.lat, vp.lng),
                                        MobileSpeedCameras.distMeters(invRaw[0], invRaw[1], refVp.lat, refVp.lng)) / Math.max(1e-4, mpp)
                                    : Double.MAX_VALUE;
                            double errWin = invWin != null
                                    ? Math.min(
                                        MobileSpeedCameras.distMeters(invWin[0], invWin[1], vp.lat, vp.lng),
                                        MobileSpeedCameras.distMeters(invWin[0], invWin[1], refVp.lat, refVp.lng)) / Math.max(1e-4, mpp)
                                    : Double.MAX_VALUE;
                            if (Math.min(errRaw, errWin) > (tiltedNav ? 55.0 : 26.0)) {
                                continue;
                            }
                        }

                        if (tiltedNav) {
                            float frac = (gy - mapBoundsPx.top) / Math.max(1f, (float) mh);
                            if (frac >= 0.48f && frac <= 0.88f) {
                                navPivotYFrac = frac;
                            }
                        } else if (refVp.tilt < 1.5f) {
                            lastMeasuredScaleRatio = (float) ratio;
                        }

                        nativeGtsMethodsByClass.put(cam.getClass(), gts);
                        nativeGtsOffsetX = offX;
                        nativeGtsOffsetY = offY;
                        nativeGtsVerifiedCamHash = System.identityHashCode(cam);
                        verifiedMapCameraRef = new WeakReference<>(cam);
                        return cam;
                    } catch (Throwable ignored) {}
                }
            }
        }
        return null;
    }

    static boolean projectNativeGeoToScreen(Object cam, double lat, double lng, float[] outXY) {
        if (cam == null) return false;
        Method gts = findNativeGtsMethodForClass(cam.getClass());
        if (gts == null) return false;
        try {
            if (!invokeNativeGts(cam, gts, lat, lng, outXY)) return false;
            if (System.identityHashCode(cam) == nativeGtsVerifiedCamHash) {
                outXY[0] += nativeGtsOffsetX;
                outXY[1] += nativeGtsOffsetY;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean queryVerifiedTiltedHomography(Rect mapBoundsPx, MobileSpeedCameras.MapViewport vp, double[] outParams) {
        if (mapBoundsPx == null || vp == null || outParams == null || outParams.length < 11) return false;
        if ("debugSim".equals(vp.source) || "gpsNav".equals(vp.source)) return false;
        int mw = mapBoundsPx.width(), mh = mapBoundsPx.height();
        if (mw < 140 || mh < 140) return false;

        boolean nav = MobileSpeedCameras.isNavigatingSnapshot();
        long now = SystemClock.elapsedRealtime();
        if (cachedHomValid
                && cachedHomW == mw && cachedHomH == mh
                && (now - cachedHomElapsed) <= (nav ? 120L : 40L)
                && !Double.isNaN(cachedHomLat)
                && MobileSpeedCameras.distMeters(vp.lat, vp.lng, cachedHomLat, cachedHomLng) <= 0.10
                && Math.abs(vp.zoom - cachedHomZoom) <= 0.001f
                && MobileSpeedCameras.angleDiff(vp.bearing, cachedHomBearing) <= 0.05
                && Math.abs(vp.tilt - cachedHomTilt) <= 0.05f) {
            System.arraycopy(cachedHomParams, 0, outParams, 0, 11);
            return true;
        }

        Object conv = resolveBoundsConverter();

        float hb = Math.max(8f, Math.min(13f, mw * 0.012f));
        float[] sxPts = {
                mapBoundsPx.left + mw * 0.28f,
                mapBoundsPx.left + mw * 0.72f,
                mapBoundsPx.left + mw * 0.24f,
                mapBoundsPx.left + mw * 0.76f,
                mapBoundsPx.left + mw * 0.50f
        };
        float[] syPts = {
                mapBoundsPx.top + mh * 0.44f,
                mapBoundsPx.top + mh * 0.44f,
                mapBoundsPx.top + mh * 0.72f,
                mapBoundsPx.top + mh * 0.72f,
                mapBoundsPx.top + mh * 0.58f
        };

        float dens = vp.density > 0f ? vp.density : 2.625f;
        boolean allowStaleNav = nav || (now - navEndedAtElapsed) > 1_200L;
        List<Object> cams = orderedCameraCandidatesForViewport(vp, allowStaleNav, mw);

        double[][] ptsLL = new double[5][];
        double[] X = new double[5];
        double[] Y = new double[5];
        double[][] matA = new double[8][8];
        double[] vecB = new double[8];
        double[] hSol = new double[8];
        double[] candidateOut = new double[11];
        float[] testXY = new float[2];
        int[] off = new int[2];

        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < cams.size(); i++) {
                Object cam = cams.get(i);
                if (pass == 0 && !camMatchesViewport(cam, vp, mw)) continue;
                if (pass == 1 && (camMatchesViewport(cam, vp, mw) || !camWithinPass1Sanity(cam, vp, mw))) continue;

                MobileSpeedCameras.MapViewport camVp = readCamViewportSafe(cam);
                MobileSpeedCameras.MapViewport refVp = camVp != null ? camVp : vp;
                double worldScale = 256.0 * dens * Math.pow(2.0, refVp.zoom);

                resolveCamLocalOffset(cam, conv, null, mapBoundsPx, refVp.tilt >= 1.5f, off);

                boolean allOk = true;
                for (int p = 0; p < 5; p++) {
                    ptsLL[p] = probeSmallBoxWithCam(cam, conv, sxPts[p] - off[0], syPts[p] - off[1], hb);
                    if (ptsLL[p] == null) {
                        allOk = false;
                        break;
                    }
                }
                if (!allOk) continue;

                double uRef = normMercU(ptsLL[4][1]);
                double vRef = normMercV(ptsLL[4][0]);
                for (int p = 0; p < 5; p++) {
                    double u = normMercU(ptsLL[p][1]);
                    double v = normMercV(ptsLL[p][0]);
                    double du = u - uRef;
                    if (du > 0.5) du -= 1.0; else if (du < -0.5) du += 1.0;
                    double dv = v - vRef;
                    X[p] = du * worldScale;
                    Y[p] = dv * worldScale;
                }

                for (int r = 0; r < 8; r++) {
                    for (int c = 0; c < 8; c++) matA[r][c] = 0.0;
                }
                for (int p = 0; p < 4; p++) {
                    double xp = X[p], yp = Y[p], sx = sxPts[p], sy = syPts[p];
                    int r0 = p * 2;
                    int r1 = r0 + 1;
                    matA[r0][0] = xp; matA[r0][1] = yp; matA[r0][2] = 1.0;
                    matA[r0][6] = -xp * sx; matA[r0][7] = -yp * sx;
                    vecB[r0] = sx;

                    matA[r1][3] = xp; matA[r1][4] = yp; matA[r1][5] = 1.0;
                    matA[r1][6] = -xp * sy; matA[r1][7] = -yp * sy;
                    vecB[r1] = sy;
                }

                if (!solveLinearSystem(matA, vecB, hSol, 8)) continue;

                for (int k = 0; k < 8; k++) candidateOut[k] = hSol[k];
                candidateOut[8] = uRef;
                candidateOut[9] = vRef;
                candidateOut[10] = worldScale;

                if (!projectHomography(candidateOut, ptsLL[4][0], ptsLL[4][1], testXY)) continue;
                if (Math.hypot(testXY[0] - sxPts[4], testXY[1] - syPts[4]) > 8.0) continue;

                if (!projectHomography(candidateOut, refVp.lat, refVp.lng, testXY)) continue;
                if (testXY[0] < mapBoundsPx.left - mw * 0.18f || testXY[0] > mapBoundsPx.right + mw * 0.18f
                        || testXY[1] < mapBoundsPx.top - mh * 0.18f || testXY[1] > mapBoundsPx.bottom + mh * 0.30f) {
                    continue;
                }
                if (camVp != null) {
                    if (!projectHomography(candidateOut, vp.lat, vp.lng, testXY)) continue;
                    if (testXY[0] < mapBoundsPx.left - mw * 0.25f || testXY[0] > mapBoundsPx.right + mw * 0.25f
                            || testXY[1] < mapBoundsPx.top - mh * 0.25f || testXY[1] > mapBoundsPx.bottom + mh * 0.35f) {
                        continue;
                    }
                    // Restore refVp projection Y if needed below for navPivotYFrac
                    projectHomography(candidateOut, refVp.lat, refVp.lng, testXY);
                }

                if (nav || refVp.tilt >= 1.8f) {
                    float frac = (testXY[1] - mapBoundsPx.top) / Math.max(1f, (float) mh);
                    if (frac >= 0.48f && frac <= 0.88f) {
                        navPivotYFrac = frac;
                    }
                }

                verifiedMapCameraRef = new WeakReference<>(cam);
                System.arraycopy(candidateOut, 0, outParams, 0, 11);
                System.arraycopy(candidateOut, 0, cachedHomParams, 0, 11);
                cachedHomCamHash = System.identityHashCode(cam);
                cachedHomW = mw;
                cachedHomH = mh;
                cachedHomLat = refVp.lat;
                cachedHomLng = refVp.lng;
                cachedHomZoom = refVp.zoom;
                cachedHomBearing = refVp.bearing;
                cachedHomTilt = refVp.tilt;
                cachedHomElapsed = now;
                cachedHomValid = true;
                return true;
            }
        }

        if (nav
                && cachedHomValid
                && cachedHomW == mw && cachedHomH == mh
                && (now - cachedHomElapsed) <= 140L
                && !Double.isNaN(cachedHomLat)
                && MobileSpeedCameras.distMeters(vp.lat, vp.lng, cachedHomLat, cachedHomLng) <= 2.0
                && Math.abs(vp.zoom - cachedHomZoom) <= 0.04f
                && MobileSpeedCameras.angleDiff(vp.bearing, cachedHomBearing) <= 1.5
                && Math.abs(vp.tilt - cachedHomTilt) <= 2.0f) {
            System.arraycopy(cachedHomParams, 0, outParams, 0, 11);
            return true;
        }
        return false;
    }

    static boolean projectHomography(double[] h, double lat, double lng, float[] outXY) {
        if (h == null || h.length < 11) return false;
        double du = normMercU(lng) - h[8];
        if (du > 0.5) du -= 1.0; else if (du < -0.5) du += 1.0;
        double dv = normMercV(lat) - h[9];
        double x = du * h[10];
        double y = dv * h[10];
        double w = h[6] * x + h[7] * y + 1.0;
        if (w <= 0.08) return false;
        float sx = (float) ((h[0] * x + h[1] * y + h[2]) / w);
        float sy = (float) ((h[3] * x + h[4] * y + h[5]) / w);
        if (Float.isNaN(sx) || Float.isNaN(sy) || Float.isInfinite(sx) || Float.isInfinite(sy)) return false;
        outXY[0] = sx;
        outXY[1] = sy;
        return true;
    }

    private static boolean solveLinearSystem(double[][] a, double[] b, double[] x, int n) {
        for (int col = 0; col < n; col++) {
            int piv = col;
            double bestAbs = Math.abs(a[col][col]);
            for (int r = col + 1; r < n; r++) {
                double v = Math.abs(a[r][col]);
                if (v > bestAbs) {
                    bestAbs = v;
                    piv = r;
                }
            }
            if (bestAbs < 1e-11) return false;
            if (piv != col) {
                double[] tmpR = a[col]; a[col] = a[piv]; a[piv] = tmpR;
                double tmpB = b[col]; b[col] = b[piv]; b[piv] = tmpB;
            }
            double diag = a[col][col];
            for (int r = col + 1; r < n; r++) {
                double factor = a[r][col] / diag;
                if (factor == 0.0) continue;
                for (int c = col; c < n; c++) {
                    a[r][c] -= factor * a[col][c];
                }
                b[r] -= factor * b[col];
            }
        }
        for (int r = n - 1; r >= 0; r--) {
            double sum = b[r];
            for (int c = r + 1; c < n; c++) {
                sum -= a[r][c] * x[c];
            }
            x[r] = sum / a[r][r];
        }
        return true;
    }

    private static void updateReaderChangeClockIfMoved(Object pos) {
        if (pos == null) return;
        try {
            MobileSpeedCameras.MapViewport vp = extractViewportFromPos(pos, 1080, 2200, 2.625f, "reader");
            if (vp == null) return;
            boolean changed = Double.isNaN(readerLastLat)
                    || Math.abs(vp.lat - readerLastLat) > 1.5e-6
                    || Math.abs(vp.lng - readerLastLng) > 1.5e-6
                    || Math.abs(vp.zoom - readerLastZoom) > 0.004f
                    || Math.abs(vp.bearing - readerLastBearing) > 0.15f
                    || Math.abs(vp.tilt - readerLastTilt) > 0.15f;
            if (changed) {
                readerLastLat = vp.lat;
                readerLastLng = vp.lng;
                readerLastZoom = vp.zoom;
                readerLastBearing = vp.bearing;
                readerLastTilt = vp.tilt;
                readerChangedElapsed = SystemClock.elapsedRealtime();
                MobileCameraOverlay.notifyCameraActivity();
            }
        } catch (Throwable ignored) {}
    }

    private static Object readPosFromCameraReader(Object reader) {
        if (reader == null) return null;
        try {
            if (camOptionalField == null) {
                String optName = parseSpecValue(MobileSpeedCameras.cameraSpec(), "crd");
                if (optName.isEmpty()) optName = "d";
                Field fd = reader.getClass().getDeclaredField(optName);
                fd.setAccessible(true);
                camOptionalField = fd;
            }
            Object opt = camOptionalField.get(reader);
            if (opt != null) {
                if (optIsPresentMethod == null) {
                    optIsPresentMethod = opt.getClass().getMethod("isPresent");
                    optGetMethod = opt.getClass().getMethod("get");
                }
                if (Boolean.TRUE.equals(optIsPresentMethod.invoke(opt))) {
                    Object pos = optGetMethod.invoke(opt);
                    if (pos != null) {
                        latestVerifiedCamPos = pos;
                        updateReaderChangeClockIfMoved(pos);
                        return pos;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object resolveCameraReader() {
        Object reader = cameraReaderRef.get();
        if (reader == null) {
            Object camCtrl = sharedCameraRef.get();
            if (camCtrl == null) {
                camCtrl = Shapes.navShared();
                if (camCtrl != null) sharedCameraRef = new WeakReference<>(camCtrl);
            }
            if (camCtrl != null) {
                try {
                    if (camReaderField == null) {
                        String rxName = parseSpecValue(MobileSpeedCameras.cameraSpec(), "crx");
                        if (rxName.isEmpty()) rxName = "x";
                        Field fx = camCtrl.getClass().getDeclaredField(rxName);
                        fx.setAccessible(true);
                        camReaderField = fx;
                    }
                    reader = camReaderField.get(camCtrl);
                    if (reader != null) cameraReaderRef = new WeakReference<>(reader);
                } catch (Throwable ignored) {}
            }
        }
        return reader;
    }

    private static Method findCamPosMethodForClass(Class<?> cls) {
        Method cachedM = mapCamPosMethods.get(cls);
        if (cachedM != null) return cachedM;
        initDynamicSpecIfNeeded();
        String cmNames = parseSpecValue(MobileSpeedCameras.cameraSpec(), "cm");
        if (!cmNames.isEmpty()) {
            String[] names = cmNames.split(",");
            for (int i = 0; i < names.length; i++) {
                String n = names[i].trim();
                if (n.isEmpty()) continue;
                Method cand = findNoArgMethodRecursive(cls, n);
                if (cand != null && specCamPosClass.equals(cand.getReturnType().getName())) {
                    mapCamPosMethods.put(cls, cand);
                    return cand;
                }
            }
        }
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                        && m.getParameterTypes().length == 0
                        && specCamPosClass.equals(m.getReturnType().getName())) {
                    m.setAccessible(true);
                    mapCamPosMethods.put(cls, m);
                    return m;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static int findCamSlotIndex(Object cam) {
        synchronized (camSlotRefs) {
            for (int i = 0; i < MAX_CAM_SLOTS; i++) {
                if (camSlotRefs[i] != null && camSlotRefs[i].get() == cam) return i;
            }
        }
        return -1;
    }

    private static boolean viewportsClose(MobileSpeedCameras.MapViewport a, MobileSpeedCameras.MapViewport b, int screenW) {
        if (a == null || b == null) return false;
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(a.lat)));
        double wPx = 256.0 * Math.max(1.0f, a.density) * Math.pow(2.0, a.zoom);
        double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, wPx);
        double maxMatchM = Math.max(8.0, Math.min(350.0, mpp * Math.max(400, screenW) * 0.035));
        return MobileSpeedCameras.distMeters(a.lat, a.lng, b.lat, b.lng) <= maxMatchM
                && Math.abs(a.zoom - b.zoom) <= 0.06f
                && MobileSpeedCameras.angleDiff(a.bearing, b.bearing) <= 1.8
                && Math.abs(a.tilt - b.tilt) <= 1.8f;
    }

    private static MobileSpeedCameras.MapViewport readNewestRecentBjow(int w, int h, float density) {
        int head = recentCamWriteIdx;
        boolean nav = MobileSpeedCameras.isNavigatingSnapshot();
        for (int off = 0; off < 4; off++) {
            int idx = (head - off) & 3;
            Object pos = recentCamPositions[idx];
            if (pos == null) continue;
            if (!nav && navEndedAtElapsed > 0L && recentCamWrittenElapsed[idx] <= navEndedAtElapsed + 450L) {
                continue;
            }
            try {
                MobileSpeedCameras.MapViewport vp = extractViewportFromPos(pos, w, h, density, "bjow");
                if (vp != null) return vp;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static MobileSpeedCameras.MapViewport readFromMapCameraController(
            int w, int h, float density,
            MobileSpeedCameras.MapViewport readerVp, MobileSpeedCameras.MapViewport recentVp) {
        long now = SystemClock.elapsedRealtime();
        lastSlotPollElapsed = now;

        boolean nav = MobileSpeedCameras.isNavigatingSnapshot();
        boolean allowNavTagged = nav || (navEndedAtElapsed > 0L && (now - navEndedAtElapsed) >= 1_200L);
        List<Object> cams = orderedCameraCandidates(allowNavTagged);

        MobileSpeedCameras.MapViewport bestVp = null;
        Object bestCam = null;
        long bestChanged = -1L;
        long bestGenuineMoved = 0L;
        long maxGenuineMoved = 0L;
        boolean bestIsGenuine = false;
        boolean bestFromAoqa = false;
        boolean bestMatchesReader = false;
        boolean bestMatchesRecent = false;

        for (int i = 0; i < cams.size(); i++) {
            Object mapCam = cams.get(i);
            try {
                Method m = findCamPosMethodForClass(mapCam.getClass());
                if (m == null) continue;
                enterInternalCamQuery();
                Object pos;
                try {
                    pos = m.invoke(mapCam);
                } finally {
                    exitInternalCamQuery();
                }
                if (pos == null) continue;
                MobileSpeedCameras.MapViewport vp = extractViewportFromPos(pos, w, h, density, "camSlot");
                if (vp == null) continue;

                int slot = findCamSlotIndex(mapCam);
                long slotChanged = 0L;
                boolean fromAoqa = false;
                boolean genuinelyMoved = false;
                if (slot >= 0) {
                    boolean notifyOverlay = false;
                    synchronized (camSlotRefs) {
                        boolean hadPrev = !Double.isNaN(camSlotLastLat[slot]);
                        boolean moved = !hadPrev
                                || Math.abs(vp.lat - camSlotLastLat[slot]) > 1.5e-6
                                || Math.abs(vp.lng - camSlotLastLng[slot]) > 1.5e-6
                                || Math.abs(vp.zoom - camSlotLastZoom[slot]) > 0.004f
                                || Math.abs(vp.bearing - camSlotLastBearing[slot]) > 0.15f
                                || Math.abs(vp.tilt - camSlotLastTilt[slot]) > 0.15f;
                        if (moved) {
                            camSlotLastLat[slot] = vp.lat;
                            camSlotLastLng[slot] = vp.lng;
                            camSlotLastZoom[slot] = vp.zoom;
                            camSlotLastBearing[slot] = vp.bearing;
                            camSlotLastTilt[slot] = vp.tilt;
                            if (hadPrev) {
                                camSlotActuallyMoved[slot] = true;
                                camSlotChangedElapsed[slot] = now;
                                notifyOverlay = true;
                            } else {
                                camSlotChangedElapsed[slot] = Math.max(camSlotChangedElapsed[slot], camSlotElapsed[slot]);
                            }
                        }
                        slotChanged = Math.max(camSlotChangedElapsed[slot], camSlotElapsed[slot]);
                        fromAoqa = camSlotFromAoqa[slot];
                        genuinelyMoved = camSlotActuallyMoved[slot];
                    }
                    if (notifyOverlay) {
                        MobileCameraOverlay.notifyCameraActivity();
                    }
                }
                if (genuinelyMoved && slotChanged > maxGenuineMoved) {
                    maxGenuineMoved = slotChanged;
                }

                boolean matchesReader = viewportsClose(vp, readerVp, w);
                boolean matchesRecent = recentVp != null
                        && lastRecentCamChangedElapsed > 0L
                        && (now - lastRecentCamChangedElapsed) <= 2_500L
                        && viewportsClose(vp, recentVp, w);

                boolean candBeatsReader = genuinelyMoved && slotChanged > readerChangedElapsed + 150L;
                boolean bestBeatsReader = bestIsGenuine && bestChanged > readerChangedElapsed + 150L;
                boolean take = false;
                if (bestVp == null) {
                    take = true;
                } else if (matchesRecent != bestMatchesRecent
                        && lastRecentCamChangedElapsed > Math.max(readerChangedElapsed, bestChanged) + 120L) {
                    take = matchesRecent;
                } else if (candBeatsReader != bestBeatsReader) {
                    take = candBeatsReader;
                } else if (!candBeatsReader && matchesReader != bestMatchesReader) {
                    take = matchesReader;
                } else if ((fromAoqa || genuinelyMoved) != (bestFromAoqa || bestIsGenuine)
                        && (bestFromAoqa || bestIsGenuine)
                        && (now - bestChanged) <= 3_500L
                        && !candBeatsReader) {
                    take = false;
                } else if (slotChanged > bestChanged + 80L) {
                    take = true;
                } else if (Math.abs(slotChanged - bestChanged) <= 80L && fromAoqa != bestFromAoqa) {
                    take = fromAoqa;
                }

                if (take) {
                    bestVp = vp;
                    bestCam = mapCam;
                    bestChanged = slotChanged;
                    bestIsGenuine = genuinelyMoved;
                    bestGenuineMoved = genuinelyMoved ? slotChanged : 0L;
                    bestFromAoqa = fromAoqa;
                    bestMatchesReader = matchesReader;
                    bestMatchesRecent = matchesRecent;
                }
            } catch (Throwable ignored) {}
        }

        if (bestVp != null) {
            bestCamSlotChangedElapsed = bestChanged > 0L ? bestChanged : 0L;
            bestGenuineSlotMovedElapsed = Math.max(bestGenuineMoved, maxGenuineMoved);
            if (!nav && bestCam != null && (bestMatchesRecent || bestMatchesReader || bestFromAoqa || bestGenuineMoved > 0L)) {
                verifiedMapCameraRef = new WeakReference<>(bestCam);
            }
            return bestVp;
        }
        return null;
    }

    private static MobileSpeedCameras.MapViewport recordLiveCamera(MobileSpeedCameras.MapViewport vp) {
        if (vp != null) {
            lastLiveCamLat = vp.lat;
            lastLiveCamLng = vp.lng;
            lastLiveCamZoom = vp.zoom;
            lastLiveCamBearing = vp.bearing;
            lastLiveCamTilt = vp.tilt;
            lastLiveCamAtElapsed = SystemClock.elapsedRealtime();
        }
        return vp;
    }

    static MobileSpeedCameras.MapViewport readMapViewportOnly(ViewGroup decor) {
        int w = decor != null && decor.getWidth() > 0 ? decor.getWidth() : 1080;
        int h = decor != null && decor.getHeight() > 0 ? decor.getHeight() : 2200;
        float density = 2.625f;
        if (decor != null) {
            try { density = decor.getResources().getDisplayMetrics().density; } catch (Throwable ignored) {}
        } else {
            Context c = Shapes.appContext();
            if (c != null) {
                try { density = c.getResources().getDisplayMetrics().density; } catch (Throwable ignored) {}
            }
        }

        boolean nav = MobileSpeedCameras.isNavigatingSnapshot();
        if (nav) {
            Object verifiedPos = readPosFromCameraReader(resolveCameraReader());
            if (verifiedPos == null) verifiedPos = latestVerifiedCamPos;
            if (verifiedPos != null) {
                try {
                    MobileSpeedCameras.MapViewport vp = extractViewportFromPos(verifiedPos, w, h, density, "reader");
                    if (vp != null) return recordLiveCamera(vp);
                } catch (Throwable ignored) {}
            }
            MobileSpeedCameras.MapViewport mapVp = readFromMapCameraController(w, h, density, null, null);
            if (mapVp != null) return recordLiveCamera(mapVp);
        } else {
            long now = SystemClock.elapsedRealtime();
            long sinceNavEnd = now - navEndedAtElapsed;

            MobileSpeedCameras.MapViewport readerVp = null;
            if (navEndedAtElapsed == 0L || sinceNavEnd >= 900L) {
                Object verifiedPos = readPosFromCameraReader(resolveCameraReader());
                if (verifiedPos == null && (now - readerChangedElapsed) < 10_000L) {
                    verifiedPos = latestVerifiedCamPos;
                }
                if (verifiedPos != null) {
                    try {
                        readerVp = extractViewportFromPos(verifiedPos, w, h, density, "reader");
                    } catch (Throwable ignored) {}
                }
            }
            MobileSpeedCameras.MapViewport recentVp = readNewestRecentBjow(w, h, density);
            MobileSpeedCameras.MapViewport slotVp = readFromMapCameraController(w, h, density, readerVp, recentVp);

            boolean recentFresh = recentVp != null
                    && lastRecentCamChangedElapsed > 0L
                    && (now - lastRecentCamChangedElapsed) <= 2_500L;

            if (readerVp != null && slotVp != null) {
                double dist = MobileSpeedCameras.distMeters(readerVp.lat, readerVp.lng, slotVp.lat, slotVp.lng);
                double cosLat = Math.max(0.25, Math.cos(Math.toRadians(readerVp.lat)));
                double wPx = 256.0 * Math.max(1.0f, readerVp.density) * Math.pow(2.0, readerVp.zoom);
                double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, wPx);
                double divergeM = Math.max(2.0, Math.min(60.0, mpp * 6.0));
                boolean diverge = dist > divergeM
                        || Math.abs(readerVp.zoom - slotVp.zoom) > 0.02f
                        || MobileSpeedCameras.angleDiff(readerVp.bearing, slotVp.bearing) > 0.6
                        || Math.abs(readerVp.tilt - slotVp.tilt) > 0.6f;

                long slotActivityElapsed = Math.max(
                        bestGenuineSlotMovedElapsed,
                        bestCamSlotChangedElapsed > 1L ? bestCamSlotChangedElapsed : 0L);

                if (!diverge) {
                    // Two independent live camera readers agree; never let a stray bjow allocation override consensus.
                    return recordLiveCamera(readerVp);
                }

                if (bestGenuineSlotMovedElapsed > readerChangedElapsed + 120L
                        && bestGenuineSlotMovedElapsed >= lastRecentCamChangedElapsed - 80L) {
                    return recordLiveCamera(slotVp);
                }
                if (recentFresh
                        && lastRecentCamChangedElapsed >= Math.max(readerChangedElapsed, slotActivityElapsed) - 80L) {
                    boolean slotMatchesRecent = viewportsClose(slotVp, recentVp, w);
                    boolean readerMatchesRecent = viewportsClose(readerVp, recentVp, w);
                    if (slotMatchesRecent && !readerMatchesRecent) {
                        return recordLiveCamera(slotVp);
                    }
                    if (readerMatchesRecent && !slotMatchesRecent) {
                        return recordLiveCamera(readerVp);
                    }
                }
                if (slotActivityElapsed > readerChangedElapsed + 120L) {
                    return recordLiveCamera(slotVp);
                }
                return recordLiveCamera(readerVp);
            }
            if (readerVp != null) {
                if (recentFresh
                        && (now - lastRecentCamChangedElapsed) <= 2_000L
                        && !viewportsClose(readerVp, recentVp, w)
                        && lastRecentCamChangedElapsed > readerChangedElapsed + 450L) {
                    return recordLiveCamera(recentVp);
                }
                return recordLiveCamera(readerVp);
            }
            if (slotVp != null) {
                long slotActivityElapsed = Math.max(
                        bestGenuineSlotMovedElapsed,
                        bestCamSlotChangedElapsed > 1L ? bestCamSlotChangedElapsed : 0L);
                if (recentFresh
                        && (now - lastRecentCamChangedElapsed) <= 2_000L
                        && (now - slotActivityElapsed) > 1_200L
                        && !viewportsClose(slotVp, recentVp, w)
                        && lastRecentCamChangedElapsed > slotActivityElapsed + 450L) {
                    return recordLiveCamera(recentVp);
                }
                return recordLiveCamera(slotVp);
            }

            if (recentVp != null) return recordLiveCamera(recentVp);

            Rect boundsPx = new Rect(0, 0, w, h);
            RectF probeOut = new RectF();
            double[] geoOut = new double[4];
            if (queryVerifiedScreenGeoBox(boundsPx, null, probeOut, geoOut)) {
                double cLat = (geoOut[0] + geoOut[2]) * 0.5;
                double cLng = (geoOut[1] + geoOut[3]) * 0.5;
                double degSpan = Math.max(1e-6, geoOut[3] - geoOut[1]);
                double worldPx = (probeOut.width() / degSpan) * 360.0;
                float z = (float) Math.max(2.0, Math.min(21.0, Math.log(worldPx / (256.0 * Math.max(1.0f, density))) / Math.log(2.0)));
                lastLiveCamLat = cLat;
                lastLiveCamLng = cLng;
                lastLiveCamZoom = z;
                lastLiveCamAtElapsed = SystemClock.elapsedRealtime();
                return new MobileSpeedCameras.MapViewport(cLat, cLng, z, lastLiveCamBearing, lastLiveCamTilt, w, h, density, true, "aoqa");
            }
        }

        int head = recentCamWriteIdx;
        for (int off = 0; off < 4; off++) {
            int idx = (head - off) & 3;
            Object pos = recentCamPositions[idx];
            if (pos == null) continue;
            if (!nav && navEndedAtElapsed > 0L && recentCamWrittenElapsed[idx] <= navEndedAtElapsed + 450L) {
                continue;
            }
            try {
                MobileSpeedCameras.MapViewport vp = extractViewportFromPos(pos, w, h, density, "bjow");
                if (vp != null) return recordLiveCamera(vp);
            } catch (Throwable ignored) {}
        }

        if (nav) {
            if (!Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng) && !Float.isNaN(lastLiveCamZoom)
                    && (SystemClock.elapsedRealtime() - lastLiveCamAtElapsed) <= 1_200L) {
                return new MobileSpeedCameras.MapViewport(lastLiveCamLat, lastLiveCamLng, lastLiveCamZoom,
                        lastLiveCamBearing, lastLiveCamTilt, w, h, density, true, "lastCam");
            }
            Location l = MobileSpeedCameras.lastLocationSnapshot();
            if (l != null) {
                Float nz = Shapes.navLiveZoom();
                float z = nz != null ? nz.floatValue() : 16.5f;
                float curHdg = MobileSpeedCameras.currentHeadingSnapshot();
                float brg = !Float.isNaN(curHdg) ? curHdg : lastLiveCamBearing;
                double[] lookAhead = MobileSpeedCameras.offsetGeo(l.getLatitude(), l.getLongitude(), brg, 65.0);
                return new MobileSpeedCameras.MapViewport(lookAhead[0], lookAhead[1], z, brg, 48f, w, h, density, true, "gpsNav");
            }
        }

        if (!Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng) && !Float.isNaN(lastLiveCamZoom)) {
            return new MobileSpeedCameras.MapViewport(lastLiveCamLat, lastLiveCamLng, lastLiveCamZoom,
                    lastLiveCamBearing, lastLiveCamTilt, w, h, density, true, "lastCam");
        }
        return null;
    }

    static MobileSpeedCameras.MapViewport readMapViewport(ViewGroup decor) {
        MobileSpeedCameras.MapViewport live = readMapViewportOnly(decor);
        if (live != null) return live;

        int w = decor != null && decor.getWidth() > 0 ? decor.getWidth() : 1080;
        int h = decor != null && decor.getHeight() > 0 ? decor.getHeight() : 2200;
        float density = 2.625f;
        Context c = Shapes.appContext();
        if (c != null) {
            try { density = c.getResources().getDisplayMetrics().density; } catch (Throwable ignored) {}
        }
        Location l = MobileSpeedCameras.lastLocationSnapshot();
        double baseLat = l != null ? l.getLatitude() : MobileSpeedCameras.fetchedLatSnapshot();
        double baseLng = l != null ? l.getLongitude() : MobileSpeedCameras.fetchedLngSnapshot();
        if (!Double.isNaN(baseLat) && !Double.isNaN(baseLng)) {
            float fallbackZoom = computeAdaptiveFallbackZoom(baseLat, baseLng, w, h, density);
            float fallbackBearing = MobileSpeedCameras.isNavigatingSnapshot()
                    ? MobileSpeedCameras.currentHeadingSnapshot()
                    : lastLiveCamBearing;
            float fallbackTilt = lastLiveCamTilt > 0f ? lastLiveCamTilt : 0f;
            return new MobileSpeedCameras.MapViewport(baseLat, baseLng, fallbackZoom, fallbackBearing, fallbackTilt, w, h, density, false);
        }
        return null;
    }

    private static float computeAdaptiveFallbackZoom(double centerLat, double centerLng, int w, int h, float density) {
        List<MobileSpeedCameras.MobileCamera> snap = MobileSpeedCameras.cachedSnapshot();
        if (snap == null || snap.isEmpty()) return 11.2f;
        double maxDistM = 3500.0;
        int inspected = 0;
        for (int i = 0; i < snap.size() && inspected < 8; i++) {
            MobileSpeedCameras.MobileCamera cam = snap.get(i);
            double dm = MobileSpeedCameras.distMeters(centerLat, centerLng, cam.lat, cam.lng);
            if (dm <= 22_000.0) {
                if (dm > maxDistM) maxDistM = dm;
                inspected++;
            }
        }
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(centerLat)));
        double halfSpanMeters = Math.max(2500.0, maxDistM * 1.28);
        double neededMetersAcross = halfSpanMeters * 2.0;
        double earthMetersAtLat = 40_075_016.686 * cosLat;
        double minDimPx = Math.max(320.0, Math.min(w, h));
        double worldPx = (minDimPx / neededMetersAcross) * earthMetersAtLat;
        double z = Math.log(worldPx / (256.0 * Math.max(1.0f, density))) / Math.log(2.0);
        return (float) Math.max(9.8, Math.min(13.2, z));
    }

    private static MobileSpeedCameras.MapViewport extractViewportFromPos(
            Object pos, int w, int h, float density, String source) throws Exception {
        if (!camIntrospected) {
            introspectCameraPosition(pos);
        }
        if (!camIntrospected || posZoomField == null) return null;

        float zoom = posZoomField.getFloat(pos);
        if (Float.isNaN(zoom) || zoom < 1.8f || zoom > 22.5f) return null;

        float bearing = 0f;
        if (posBearingField != null) {
            try {
                float b = posBearingField.getFloat(pos);
                if (!Float.isNaN(b) && b >= -360f && b <= 720f) bearing = ((b % 360f) + 360f) % 360f;
            } catch (Throwable ignored) {}
        }

        float tilt = 0f;
        if (posTiltField != null) {
            try {
                float t = posTiltField.getFloat(pos);
                if (!Float.isNaN(t) && t >= 0f && t <= 88f) tilt = t;
            } catch (Throwable ignored) {}
        }

        Object targetObj = null;
        if (posTargetField != null) targetObj = posTargetField.get(pos);
        else if (posTargetMethod != null) targetObj = posTargetMethod.invoke(pos);
        if (targetObj == null) return null;

        double[] coords = readLatLngWithBoundMode(targetObj);
        if (coords == null) return null;

        double lat = coords[0], lng = coords[1];
        if (!isValidNonZeroLatLng(lat, lng)) return null;
        return new MobileSpeedCameras.MapViewport(lat, lng, zoom, bearing, tilt, w, h, density, true, source);
    }

    static boolean isValidNonZeroLatLng(double lat, double lng) {
        if (Double.isNaN(lat) || Double.isNaN(lng) || Double.isInfinite(lat) || Double.isInfinite(lng)) return false;
        if (Math.abs(lat) > 85.2 || Math.abs(lng) > 180.0) return false;
        return !(Math.abs(lat) < 1e-5 && Math.abs(lng) < 1e-5);
    }

    private static double[] readLatLngWithBoundMode(Object targetObj) throws Exception {
        switch (targetMode) {
            case TARGET_LATLNG_FIELDS:
                return new double[]{latLngLatField.getDouble(targetObj), latLngLngField.getDouble(targetObj)};
            case TARGET_POINT_METHODS:
                return new double[]{
                        ((Number) pointLatMethod.invoke(targetObj)).doubleValue(),
                        ((Number) pointLngMethod.invoke(targetObj)).doubleValue()
                };
            case TARGET_NESTED_METHOD_LATLNG: {
                Object inner = nestedUnwrapMethod.invoke(targetObj);
                return inner == null ? null : new double[]{latLngLatField.getDouble(inner), latLngLngField.getDouble(inner)};
            }
            case TARGET_NESTED_METHOD_POINT: {
                Object inner = nestedUnwrapMethod.invoke(targetObj);
                return inner == null ? null : new double[]{
                        ((Number) pointLatMethod.invoke(inner)).doubleValue(),
                        ((Number) pointLngMethod.invoke(inner)).doubleValue()
                };
            }
            case TARGET_NESTED_FIELD_LATLNG: {
                Object inner = nestedUnwrapField.get(targetObj);
                return inner == null ? null : new double[]{latLngLatField.getDouble(inner), latLngLngField.getDouble(inner)};
            }
            case TARGET_NESTED_FIELD_POINT: {
                Object inner = nestedUnwrapField.get(targetObj);
                return inner == null ? null : new double[]{
                        ((Number) pointLatMethod.invoke(inner)).doubleValue(),
                        ((Number) pointLngMethod.invoke(inner)).doubleValue()
                };
            }
            case TARGET_TOSTRING:
                return parseLatLngString(targetObj.toString());
            default:
                return null;
        }
    }

    private static synchronized void introspectCameraPosition(Object pos) {
        if (camIntrospected || pos == null) return;
        Class<?> cls = pos.getClass();
        String spec = MobileSpeedCameras.cameraSpec();
        String specZoomField = parseSpecValue(spec, "zf");
        String specTargetField = parseSpecValue(spec, "tf");
        String specTargetMethod = parseSpecValue(spec, "tm");
        String specBearingField = parseSpecValue(spec, "bf");
        String specTiltField = parseSpecValue(spec, "tlf");

        Field zf = null;
        if (!specZoomField.isEmpty()) {
            zf = findDeclaredFieldRecursive(cls, specZoomField);
        }
        if (zf == null) {
            zf = findDeclaredFieldRecursive(cls, "q");
        }
        if (zf == null) return;
        try {
            float zSample = zf.getFloat(pos);
            if (Float.isNaN(zSample) || zSample < 1.8f || zSample > 22.5f) {
                return;
            }
        } catch (Throwable t) {
            return;
        }
        posZoomField = zf;

        if (!specBearingField.isEmpty() && posBearingField == null) {
            posBearingField = findDeclaredFieldRecursive(cls, specBearingField);
        }
        if (!specTiltField.isEmpty() && posTiltField == null) {
            posTiltField = findDeclaredFieldRecursive(cls, specTiltField);
        }
        if (posTiltField == null && posBearingField != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType() != float.class) continue;
                if (f.getName().equals(zf.getName())) continue;
                if (f.getName().equals(posBearingField.getName())) continue;
                try {
                    f.setAccessible(true);
                    float tv = f.getFloat(pos);
                    if (!Float.isNaN(tv) && tv >= 0f && tv <= 90f) {
                        posTiltField = f;
                        break;
                    }
                } catch (Throwable ignored) {}
            }
        }

        if (!specTargetField.isEmpty()) {
            Field tf = findDeclaredFieldRecursive(cls, specTargetField);
            if (tf != null) {
                try {
                    Object sample = tf.get(pos);
                    if (bindTargetAccessor(sample, true)) {
                        posTargetField = tf;
                        posTargetMethod = null;
                        camIntrospected = true;
                        return;
                    }
                } catch (Throwable ignored) {}
            }
        }

        if (!specTargetMethod.isEmpty()) {
            Method tm = findNoArgMethodRecursive(cls, specTargetMethod);
            if (tm != null) {
                try {
                    Object sample = tm.invoke(pos);
                    if (bindTargetAccessor(sample, true)) {
                        posTargetMethod = tm;
                        posTargetField = null;
                        camIntrospected = true;
                        return;
                    }
                } catch (Throwable ignored) {}
            }
        }

        for (Field f : cls.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
            try {
                f.setAccessible(true);
                Object sample = f.get(pos);
                if (bindTargetAccessor(sample, true)) {
                    posTargetField = f;
                    posTargetMethod = null;
                    camIntrospected = true;
                    return;
                }
            } catch (Throwable ignored) {}
        }

        for (Method m : cls.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())
                    || m.getParameterTypes().length != 0
                    || m.getReturnType().isPrimitive()
                    || m.getReturnType() == String.class
                    || m.getReturnType() == Class.class) {
                continue;
            }
            try {
                m.setAccessible(true);
                Object sample = m.invoke(pos);
                if (bindTargetAccessor(sample, true)) {
                    posTargetMethod = m;
                    posTargetField = null;
                    camIntrospected = true;
                    return;
                }
            } catch (Throwable ignored) {}
        }
    }

    static Field findDeclaredFieldRecursive(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (Throwable ignored) {}
            cur = cur.getSuperclass();
        }
        return null;
    }

    static Method findNoArgMethodRecursive(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (Throwable ignored) {}
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static Method findNoArgDoubleMethod(Class<?> cls, String name) {
        Method m = findNoArgMethodRecursive(cls, name);
        return (m != null && m.getReturnType() == double.class) ? m : null;
    }

    private static boolean bindTargetAccessor(Object sample, boolean allowNested) {
        if (sample == null) return false;
        initDynamicSpecIfNeeded();
        Class<?> tc = sample.getClass();
        String clsName = tc.getName();

        if (specPointClass.equals(clsName)) {
            Method mb = findNoArgDoubleMethod(tc, specPointLatMethod);
            Method md = findNoArgDoubleMethod(tc, specPointLngMethod);
            if ((mb == null || md == null) && (!"b".equals(specPointLatMethod) || !"d".equals(specPointLngMethod))) {
                mb = findNoArgDoubleMethod(tc, "b");
                md = findNoArgDoubleMethod(tc, "d");
            }
            if (mb != null && md != null) {
                try {
                    double la = ((Number) mb.invoke(sample)).doubleValue();
                    double lo = ((Number) md.invoke(sample)).doubleValue();
                    if (isValidNonZeroLatLng(la, lo)) {
                        targetMode = TARGET_POINT_METHODS;
                        pointLatMethod = mb;
                        pointLngMethod = md;
                        return true;
                    }
                } catch (Throwable ignored) {}
            }
        }

        Field fa = findDeclaredFieldRecursive(tc, specLatLngLatField);
        Field fb = findDeclaredFieldRecursive(tc, specLatLngLngField);
        if ((fa == null || fb == null || fa.getType() != double.class || fb.getType() != double.class)
                && (!"a".equals(specLatLngLatField) || !"b".equals(specLatLngLngField))) {
            fa = findDeclaredFieldRecursive(tc, "a");
            fb = findDeclaredFieldRecursive(tc, "b");
        }
        if (fa != null && fb != null && fa.getType() == double.class && fb.getType() == double.class) {
            try {
                double la = fa.getDouble(sample);
                double lo = fb.getDouble(sample);
                if (isValidNonZeroLatLng(la, lo)) {
                    targetMode = TARGET_LATLNG_FIELDS;
                    latLngLatField = fa;
                    latLngLngField = fb;
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        Method mb = findNoArgDoubleMethod(tc, specPointLatMethod);
        Method md = findNoArgDoubleMethod(tc, specPointLngMethod);
        if ((mb == null || md == null) && (!"b".equals(specPointLatMethod) || !"d".equals(specPointLngMethod))) {
            mb = findNoArgDoubleMethod(tc, "b");
            md = findNoArgDoubleMethod(tc, "d");
        }
        if (mb != null && md != null) {
            try {
                double la = ((Number) mb.invoke(sample)).doubleValue();
                double lo = ((Number) md.invoke(sample)).doubleValue();
                if (isValidNonZeroLatLng(la, lo)) {
                    targetMode = TARGET_POINT_METHODS;
                    pointLatMethod = mb;
                    pointLngMethod = md;
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        if (allowNested) {
            for (Field nf : tc.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(nf.getModifiers()) || nf.getType().isPrimitive()) continue;
                try {
                    nf.setAccessible(true);
                    Object inner = nf.get(sample);
                    if (inner != null && inner != sample && bindTargetAccessor(inner, false)) {
                        nestedUnwrapField = nf;
                        targetMode = (targetMode == TARGET_LATLNG_FIELDS)
                                ? TARGET_NESTED_FIELD_LATLNG : TARGET_NESTED_FIELD_POINT;
                        return true;
                    }
                } catch (Throwable ignored) {}
            }
            for (Method nm : tc.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(nm.getModifiers())
                        || nm.getParameterTypes().length != 0
                        || nm.getReturnType().isPrimitive()
                        || nm.getReturnType() == String.class
                        || nm.getReturnType() == Class.class) {
                    continue;
                }
                try {
                    nm.setAccessible(true);
                    Object inner = nm.invoke(sample);
                    if (inner != null && inner != sample && bindTargetAccessor(inner, false)) {
                        nestedUnwrapMethod = nm;
                        targetMode = (targetMode == TARGET_LATLNG_FIELDS)
                                ? TARGET_NESTED_METHOD_LATLNG : TARGET_NESTED_METHOD_POINT;
                        return true;
                    }
                } catch (Throwable ignored) {}
            }
        }

        try {
            String s = sample.toString();
            if (s != null && s.indexOf("lat/lng") >= 0) {
                double[] parsed = parseLatLngString(s);
                if (parsed != null && isValidNonZeroLatLng(parsed[0], parsed[1])) {
                    targetMode = TARGET_TOSTRING;
                    return true;
                }
            }
        } catch (Throwable ignored) {}

        return false;
    }

    static double[] parseLatLngString(String s) {
        if (s == null) return null;
        int open = s.indexOf('(');
        int comma = open >= 0 ? s.indexOf(',', open) : -1;
        int close = comma >= 0 ? s.indexOf(')', comma) : -1;
        if (open < 0 || comma < 0 || close < 0) return null;
        try {
            double lat = Double.parseDouble(s.substring(open + 1, comma).trim());
            double lng = Double.parseDouble(s.substring(comma + 1, close).trim());
            return new double[]{lat, lng};
        } catch (Throwable t) {
            return null;
        }
    }

    static String parseSpecValue(String spec, String key) {
        if (spec == null || spec.isEmpty()) return "";
        String prefix = key + "=";
        String[] parts = spec.split(";");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].startsWith(prefix)) return parts[i].substring(prefix.length()).trim();
        }
        return "";
    }

    static boolean hasLatLngDoubleFields(Class<?> c) {
        if (c == null || c.isPrimitive() || c == String.class) return false;
        initDynamicSpecIfNeeded();
        try {
            Field fa = findDeclaredFieldRecursive(c, specLatLngLatField);
            Field fb = findDeclaredFieldRecursive(c, specLatLngLngField);
            if (fa != null && fb != null && fa.getType() == double.class && fb.getType() == double.class) {
                return true;
            }
            if (!"a".equals(specLatLngLatField) || !"b".equals(specLatLngLngField)) {
                fa = findDeclaredFieldRecursive(c, "a");
                fb = findDeclaredFieldRecursive(c, "b");
                return fa != null && fb != null && fa.getType() == double.class && fb.getType() == double.class;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static double[] extractLatLngFromAnyObject(Object obj) {
        if (obj == null) return null;
        initDynamicSpecIfNeeded();
        try {
            Class<?> tc = obj.getClass();
            Field fa = findDeclaredFieldRecursive(tc, specLatLngLatField);
            Field fb = findDeclaredFieldRecursive(tc, specLatLngLngField);
            if ((fa == null || fb == null || fa.getType() != double.class || fb.getType() != double.class)
                    && (!"a".equals(specLatLngLatField) || !"b".equals(specLatLngLngField))) {
                fa = findDeclaredFieldRecursive(tc, "a");
                fb = findDeclaredFieldRecursive(tc, "b");
            }
            if (fa != null && fb != null && fa.getType() == double.class && fb.getType() == double.class) {
                double la = fa.getDouble(obj);
                double lo = fb.getDouble(obj);
                if (isValidNonZeroLatLng(la, lo)) return new double[]{la, lo};
            }
            Method mb = findNoArgDoubleMethod(tc, specPointLatMethod);
            Method md = findNoArgDoubleMethod(tc, specPointLngMethod);
            if ((mb == null || md == null) && (!"b".equals(specPointLatMethod) || !"d".equals(specPointLngMethod))) {
                mb = findNoArgDoubleMethod(tc, "b");
                md = findNoArgDoubleMethod(tc, "d");
            }
            if (mb != null && md != null) {
                double la = ((Number) mb.invoke(obj)).doubleValue();
                double lo = ((Number) md.invoke(obj)).doubleValue();
                if (isValidNonZeroLatLng(la, lo)) return new double[]{la, lo};
            }
            String s = obj.toString();
            if (s != null && s.indexOf("lat/lng") >= 0) {
                double[] parsed = parseLatLngString(s);
                if (parsed != null && isValidNonZeroLatLng(parsed[0], parsed[1])) return parsed;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static void recordProjectionDiag(String tier, String vpSrc, float pivX, float pivY) {
        diagActiveTier = tier != null ? tier : "";
        diagVpSrc = vpSrc != null ? vpSrc : "";
        diagPivotX = pivX;
        diagPivotY = pivY;
        long now = SystemClock.elapsedRealtime();
        if (MobileSpeedCameras.DEBUG_HUD && (now - diagLastLogMs) >= 1_500L) {
            diagLastLogMs = now;
            android.util.Log.i("UA", "projDiag tier=" + diagActiveTier + " vpSrc=" + diagVpSrc
                    + " piv=" + Math.round(pivX) + "," + Math.round(pivY));
        }
    }

    static String diagActiveTier() { return diagActiveTier; }
    static float diagPivotX() { return diagPivotX; }
    static float diagPivotY() { return diagPivotY; }
}
