package fr.josselinonduty.snapchat.travel;

import android.graphics.PointF;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Reflection bridge to the original Snap Map (Mapbox MapView + native MapSdk camera).
 * Gives the travel UI the live camera centre, screen<->LatLng projection and camera moves
 * without drawing a second map. Every entry point is null-safe and swallows reflection
 * failures so a Snapchat update degrades to "map unavailable" instead of crashing.
 */
public final class SnapMapBridge {
    private static final String TAG = "SnapTweaksMapBridge";

    private final View mapView;
    private final Object nativeMap;
    private final Object cameraManager;
    private final Class<?> latLngClass;
    private final Class<?> latLngDoubleClass;
    private final Class<?> cameraOptionsClass;
    private final Class<?> animationOptionsClass;
    private final Method getCameraPosition;
    private final Method latLngForPixel;
    private final Method pixelForLatLng;
    private final Method moveToCenter;
    private final Method latGetLat;
    private final Method latGetLon;
    private final Field camTarget;
    private final Field camZoom;
    private final Field camBearing;
    private final Constructor<?> latLngCtor;
    private final Constructor<?> latLngDoubleCtor;
    private final Constructor<?> cameraOptionsCtor;

    private SnapMapBridge(View mapView, Object nativeMap, Object cameraManager,
                          Class<?> latLngClass, Class<?> latLngDoubleClass,
                          Class<?> cameraOptionsClass, Class<?> animationOptionsClass,
                          Method getCameraPosition, Method latLngForPixel, Method pixelForLatLng,
                          Method moveToCenter, Method latGetLat, Method latGetLon,
                          Field camTarget, Field camZoom, Field camBearing,
                          Constructor<?> latLngCtor, Constructor<?> latLngDoubleCtor,
                          Constructor<?> cameraOptionsCtor) {
        this.mapView = mapView;
        this.nativeMap = nativeMap;
        this.cameraManager = cameraManager;
        this.latLngClass = latLngClass;
        this.latLngDoubleClass = latLngDoubleClass;
        this.cameraOptionsClass = cameraOptionsClass;
        this.animationOptionsClass = animationOptionsClass;
        this.getCameraPosition = getCameraPosition;
        this.latLngForPixel = latLngForPixel;
        this.pixelForLatLng = pixelForLatLng;
        this.moveToCenter = moveToCenter;
        this.latGetLat = latGetLat;
        this.latGetLon = latGetLon;
        this.camTarget = camTarget;
        this.camZoom = camZoom;
        this.camBearing = camBearing;
        this.latLngCtor = latLngCtor;
        this.latLngDoubleCtor = latLngDoubleCtor;
        this.cameraOptionsCtor = cameraOptionsCtor;
    }

    public static final class Camera {
        public final double lat;
        public final double lon;
        public final double zoom;
        public final double bearing;

        Camera(double lat, double lon, double zoom, double bearing) {
            this.lat = lat;
            this.lon = lon;
            this.zoom = zoom;
            this.bearing = bearing;
        }
    }

    /** Locates the Mapbox map view inside MapScreenRoot and binds its native camera/projection. */
    public static SnapMapBridge find(View root) {
        if (root == null) return null;
        try {
            View mapView = findMapView(root);
            if (mapView == null) return null;
            ClassLoader cl = mapView.getClass().getClassLoader();
            Field tField = findField(mapView.getClass(), "t");
            if (tField == null) return null;
            Object nativeMap = tField.get(mapView);
            if (nativeMap == null) return null;
            Class<?> nmClass = nativeMap.getClass();

            Method getCam = nmClass.getMethod("i");
            Method latLngForPixel = nmClass.getMethod("o", PointF.class);
            Class<?> latLngClass = Class.forName("com.mapbox.mapboxsdk.geometry.LatLng", false, cl);
            Method pixelForLatLng = nmClass.getMethod("v", latLngClass);
            Method latGetLat = latLngClass.getMethod("a");
            Method latGetLon = latLngClass.getMethod("b");
            Constructor<?> latLngCtor = latLngClass.getConstructor(double.class, double.class);

            Object cameraPosition = getCam.invoke(nativeMap);
            if (cameraPosition == null) return null;
            Class<?> camClass = cameraPosition.getClass();
            Field camTarget = camClass.getField("target");
            Field camZoom = camClass.getField("zoom");
            Field camBearing = camClass.getField("bearing");

            Class<?> latLngDoubleClass = Class.forName("com.snapchat.client.snap_maps_sdk.LatLngDouble", false, cl);
            Class<?> cameraOptionsClass = Class.forName("com.snapchat.client.snap_maps_sdk.CMCameraOptions", false, cl);
            Class<?> animationOptionsClass = Class.forName("com.snapchat.client.snap_maps_sdk.CMAnimationOptions", false, cl);
            Constructor<?> latLngDoubleCtor = latLngDoubleClass.getConstructor(double.class, double.class);
            Constructor<?> cameraOptionsCtor = cameraOptionsClass.getConstructor(Double.class, Double.class, Double.class, String.class);

            Object gestures = findField(mapView.getClass(), "t0") != null ? findField(mapView.getClass(), "t0").get(mapView) : null;
            Object cameraManager = gestures == null ? null : findField(gestures.getClass(), "e").get(gestures);
            Method moveToCenter = null;
            if (cameraManager != null) {
                moveToCenter = cameraManager.getClass().getMethod("moveToCenter", latLngDoubleClass, cameraOptionsClass, animationOptionsClass);
            }
            return new SnapMapBridge(mapView, nativeMap, cameraManager, latLngClass, latLngDoubleClass,
                    cameraOptionsClass, animationOptionsClass, getCam, latLngForPixel, pixelForLatLng,
                    moveToCenter, latGetLat, latGetLon, camTarget, camZoom, camBearing,
                    latLngCtor, latLngDoubleCtor, cameraOptionsCtor);
        } catch (Throwable t) {
            Log.w(TAG, "bridge unavailable: " + t);
            return null;
        }
    }

    private static View findMapView(View v) {
        if (v == null) return null;
        Class<?> c = v.getClass();
        while (c != null) {
            if ("com.mapbox.mapboxsdk.maps.e".equals(c.getName())) return v;
            c = c.getSuperclass();
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View found = findMapView(g.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Field findField(Class<?> cls, String name) {
        Class<?> c = cls;
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private boolean onUiThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    /** Current map camera target + zoom/bearing. Null if native map is not ready. */
    public Camera camera() {
        if (!onUiThread()) return null;
        try {
            Object pos = getCameraPosition.invoke(nativeMap);
            if (pos == null) return null;
            Object target = camTarget.get(pos);
            if (target == null) return null;
            double lat = (Double) latGetLat.invoke(target);
            double lon = (Double) latGetLon.invoke(target);
            double zoom = camZoom.getDouble(pos);
            double bearing = camBearing.getDouble(pos);
            if (lat == 0.0 && lon == 0.0 && zoom <= 0) return null;
            return new Camera(lat, lon, zoom, bearing);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Converts a screen pixel (relative to the full-screen map view) to a LatLng. */
    public LocationSpoofer.LatLng screenToLatLng(float x, float y) {
        if (!onUiThread()) return null;
        try {
            Object latLng = latLngForPixel.invoke(nativeMap, new PointF(x, y));
            if (latLng == null) return null;
            double lat = (Double) latGetLat.invoke(latLng);
            double lon = (Double) latGetLon.invoke(latLng);
            return new LocationSpoofer.LatLng(lat, lon);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Projects a LatLng to screen pixels; returns null when the map is not ready. */
    public float[] latLngToScreen(double lat, double lon) {
        if (!onUiThread()) return null;
        try {
            Object ll = latLngCtor.newInstance(lat, lon);
            Object p = pixelForLatLng.invoke(nativeMap, ll);
            if (!(p instanceof PointF)) return null;
            PointF pf = (PointF) p;
            return new float[]{pf.x, pf.y};
        } catch (Throwable t) {
            return null;
        }
    }

    /** Moves the original Snap Map camera (instant) to a coordinate with the given zoom. */
    public boolean moveTo(double lat, double lon, double zoom) {
        if (!onUiThread() || cameraManager == null || moveToCenter == null) return false;
        try {
            Object target = latLngDoubleCtor.newInstance(lat, lon);
            Object opts = cameraOptionsCtor.newInstance(Double.valueOf(zoom), null, null, null);
            moveToCenter.invoke(cameraManager, target, opts, null);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "moveTo failed: " + t);
            return false;
        }
    }

    public View mapView() {
        return mapView;
    }

    public boolean isUsable() {
        return camera() != null;
    }
}
