package app.dutchpharaoh.extension.maps;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Chooses between the flat map and the globe, from how far the map is zoomed out. */
public final class Globe {
    private static final String TAG = "MapsGlobe";
    /** Maps' own names for its two renderer modes. */
    static final int FLAT = 1, GLOBE = 2;
    static final int NONE = 0, SATELLITE = 1, TERRAIN = 2;
    /** Two levels, so that the map does not flip back and forth around a single one. */
    static final float GLOBE_BELOW = 4.0f, FLAT_ABOVE = 4.4f;

    private static final List<WeakReference<Map<?, ?>>> layerMaps = new CopyOnWriteArrayList<>();
    private static final List<WeakReference<Object>> controllers = new CopyOnWriteArrayList<>();

    /** What to add to the zoom. */
    private static final ThreadLocal<Float> correction = new ThreadLocal<>();

    /** Only touched on the main thread, apart from asking whether there is any. */
    private static final Map<View, WeakReference<SatelliteGlobe>> satellites = Collections.synchronizedMap(new WeakHashMap<>());

    /** Only while holding the lock on it. */
    private static final Map<View, Fade> fades = new WeakHashMap<>();

    private Globe() {}

    /** Called for every camera change of every map; must be quick and must never throw. */
    public static int mode(Object controller, View view, double latitude, double longitude,
                           float bearing, float tilt, float zoom, int current) {
        try {
            remember(controllers, controller);
            // Android Auto draws on a display of its own: always flat there.
            Display display = view.getDisplay();
            boolean onPhone = display != null && display.getDisplayId() == 0;
            int picture = onPhone ? pictureLayer() : NONE;
            satellite(view, picture == SATELLITE ? new double[] {latitude, longitude, bearing, tilt, zoom} : null);
            int mode = onPhone ? choose(zoom, current, picture != NONE) : FLAT;
            if (onPhone && picture == NONE) {
                Fade fade;
                synchronized (fades) {
                    fade = fades.get(view);
                    if (fade == null) fades.put(view, fade = new Fade());
                }
                mode = fade.next(view, new double[] {latitude, longitude, bearing, tilt, zoom}, current, mode);
            }
            correction.set(mode == GLOBE ? (float) GlobeCamera.forMaps(latitude, zoom) : 0f);
            return mode;
        } catch (Throwable t) {
            Log.w(TAG, "mode", t);
            correction.remove();
            return FLAT;
        }
    }

    /** The zoom to draw with. Called right after mode(), on the same thread; Maps itself keeps its own zoom. */
    public static float zoom(float zoom) {
        Float add = correction.get();
        return add == null ? zoom : zoom + add;
    }

    static int choose(float zoom, int current, boolean pictures) {
        // Maps' own globe cannot bend the pictures of satellite and terrain.
        if (pictures || Float.isNaN(zoom)) return FLAT;
        return zoom < (current == GLOBE ? FLAT_ABOVE : GLOBE_BELOW) ? GLOBE : FLAT;
    }

    /** Shows our own globe over the map, or hides it when there is no camera or it is close by. */
    private static void satellite(View map, double[] camera) {
        if (camera == null && satellites.isEmpty()) return;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            satelliteNow(map, camera);
        } else {
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    satelliteNow(map, camera);
                } catch (Throwable t) {
                    Log.w(TAG, "satellite", t);
                }
            });
        }
    }

    private static void satelliteNow(View map, double[] camera) {
        WeakReference<SatelliteGlobe> known = satellites.get(map);
        SatelliteGlobe globe = known == null ? null : known.get();
        boolean shown = globe != null && globe.getVisibility() == View.VISIBLE;
        if (camera == null || choose((float) camera[4], shown ? GLOBE : FLAT, false) == FLAT) {
            if (shown) globe.setVisibility(View.GONE);
            return;
        }
        ViewParent parent = map.getParent();
        if (!(parent instanceof ViewGroup)) return;
        if (globe == null || globe.getParent() != parent) {
            if (globe != null && globe.getParent() instanceof ViewGroup) ((ViewGroup) globe.getParent()).removeView(globe);
            globe = new SatelliteGlobe(map.getContext());
            globe.show(camera);
            ((ViewGroup) parent).addView(globe, ((ViewGroup) parent).indexOfChild(map) + 1, map.getLayoutParams());
            satellites.put(map, new WeakReference<>(globe));
        }
        globe.show(camera);
        if (globe.getVisibility() != View.VISIBLE) globe.setVisibility(View.VISIBLE);
    }

    /**
     * How many views Maps itself has put in the map's container. Maps stops with an error when that is not
     * exactly one, on every change of screen, and ours are in there too.
     */
    public static int children(ViewGroup container) {
        int count = 0;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (!(child instanceof SatelliteGlobe) && !(child instanceof Fade.Picture)) count++;
        }
        return count;
    }

    /** The layers that are on, for one map; Maps keeps this map up to date itself. */
    public static void layers(Map<?, ?> on) {
        remember(layerMaps, on);
    }

    static int pictureLayer() {
        int found = NONE;
        for (WeakReference<Map<?, ?>> reference : layerMaps) {
            Map<?, ?> on = reference.get();
            if (on == null) {
                layerMaps.remove(reference);
                continue;
            }
            for (Object layer : on.keySet()) {
                String name = layer instanceof Enum ? ((Enum<?>) layer).name() : "";
                if (name.equals("SATELLITE")) return SATELLITE;
                if (name.equals("TERRAIN")) found = TERRAIN;
            }
        }
        return found;
    }

    /** A layer goes on or off while the camera stands still: have every map choose again. */
    public static void layerChanged() {
        try {
            new Handler(Looper.getMainLooper()).post(Globe::refresh);
        } catch (Throwable t) {
            Log.w(TAG, "layerChanged", t);
        }
    }

    static void refresh() {
        for (WeakReference<Object> reference : controllers) {
            Object controller = reference.get();
            if (controller == null) {
                controllers.remove(reference);
                continue;
            }
            try {
                repeatCamera(controller);
            } catch (Throwable t) {
                Log.w(TAG, "refresh", t);
            }
        }
    }

    /** Sends the last camera again through the method (camera, boolean, boolean) that asks for the mode. */
    private static void repeatCamera(Object controller) throws Exception {
        for (Method method : controller.getClass().getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (method.getReturnType() != void.class || types.length != 3
                    || types[1] != boolean.class || types[2] != boolean.class || types[0].isPrimitive()) continue;
            for (Field field : controller.getClass().getDeclaredFields()) {
                if (field.getType() != types[0]) continue;
                field.setAccessible(true);
                Object camera = field.get(controller);
                if (camera == null) return;
                // Maps ignores a camera it already has, so make it forget this one first.
                field.set(controller, null);
                method.setAccessible(true);
                method.invoke(controller, camera, false, false);
                return;
            }
        }
    }

    private static <T> void remember(List<WeakReference<T>> list, T item) {
        for (WeakReference<T> reference : list) if (reference.get() == item) return;
        list.add(new WeakReference<>(item));
    }
}
