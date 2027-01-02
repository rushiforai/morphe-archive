package tw.maps;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The points on one map while nothing is navigated. They are labels like those of the cameras on a route, made with what
 * Maps has for its own. It looks where the map is a few times a second, only while the map can be seen, and does nothing
 * but that as long as the map stands still. All of it on the main thread.
 */
abstract class MapPoints {
    private static final long LOOK_MS = 400;
    /** After so many failures it is over until the map is opened anew: never in the way of the map itself. */
    private static final int ENOUGH = 3;

    private final String tag;
    /** How large things are on it, against what they are on the phone, and how much more of the map is looked at. */
    private final float size, more;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Map<String, Object> shown = new HashMap<>();
    private Object maker;
    private PointsInView view;
    private Points of;
    private boolean dark, speed, tech;
    private int failed;

    MapPoints(String tag, float size, float more) {
        this.tag = tag; this.size = size; this.more = more;
    }

    /** The screen the map is on, or null if it is gone. */
    abstract Context screen();
    abstract boolean wanted(Context screen);
    abstract boolean night(Context screen) throws ReflectiveOperationException;
    /** Where the map is (bkii), or null. */
    abstract Object camera() throws ReflectiveOperationException;
    /** What makes labels (aiob) by day or by night, or null as long as the map has nothing to draw them with. */
    abstract Object maker(Context screen, boolean dark) throws ReflectiveOperationException;
    /** What the labels belong to (cwms). */
    abstract Object holder() throws ReflectiveOperationException;

    final void start() {
        failed = 0;
        main.removeCallbacks(look);
        main.postDelayed(look, LOOK_MS);
    }

    final void stop() { main.removeCallbacks(look); }

    /** The labels went with their map. */
    final void forget() {
        shown.clear();
        maker = null; view = null; of = null;
    }

    private final Runnable look = new Runnable() {
        @Override public void run() {
            try {
                follow();
                failed = 0;
            } catch (Throwable t) {
                Log.w(tag, "points not shown", t);
                if (++failed >= ENOUGH) { clear(); return; }
            }
            main.postDelayed(this, LOOK_MS);
        }
    };

    private void follow() throws ReflectiveOperationException {
        Context here = screen();
        if (here == null) return;
        boolean cars = ManagerSettings.speedCameras(here), local = ManagerSettings.techEnforcement(here);
        // While navigating those on the route are there, and more would only be in the way.
        if (!wanted(here) || !cars && !local || SpeedCameraAlerts.navigating()) {
            clear();
            return;
        }
        Points points = PointsStore.get(here.getApplicationContext());
        if (points == null) return;
        Object at = camera();
        if (at == null) return;
        Object middle = NativeCameraEvents.get(at, "a");
        double lat = (double) NativeCameraEvents.get(middle, "a"), lng = (double) NativeCameraEvents.get(middle, "b");
        float zoom = (float) NativeCameraEvents.get(at, "h");
        boolean night = night(here);
        if (night != dark || cars != speed || local != tech || points != of) {
            clear();
            if (night != dark) maker = null;
            dark = night; speed = cars; tech = local; of = points;
        }
        DisplayMetrics screen = here.getResources().getDisplayMetrics();
        PointsInView now = PointsInView.of(lat, lng, zoom, more * screen.widthPixels / screen.density, more * screen.heightPixels / screen.density);
        if (view != null && view.covers(now)) return;
        if (!show(here, now.find(points, cars, local), screen.density * size)) return;
        view = now;
        Log.i(tag, shown.size() + " points at zoom " + zoom);
    }

    /** False if there is nothing to draw with yet. */
    private boolean show(Context here, List<PointsInView.Mark> marks, float density) throws ReflectiveOperationException {
        Set<String> wanted = new HashSet<>();
        for (PointsInView.Mark mark : marks) wanted.add(mark.id);
        for (Iterator<Map.Entry<String, Object>> i = shown.entrySet().iterator(); i.hasNext(); ) {
            Map.Entry<String, Object> old = i.next();
            if (wanted.contains(old.getKey())) continue;
            i.remove();
            NativeCameraEvents.call(old.getValue(), "b");
        }
        if (marks.isEmpty()) return true;
        if (maker == null && (maker = maker(here, dark)) == null) return false;
        Object holder = holder();
        for (PointsInView.Mark mark : marks) {
            if (shown.containsKey(mark.id)) continue;
            Object label = NativeCameraUi.place(maker, holder, mark.lat, mark.lng, NativeCameraIcons.icon(mark.kind, NativeCameraIcons.MARKER_DP, density, true, dark));
            if (label != null) shown.put(mark.id, label);
        }
        return true;
    }

    final void clear() {
        view = null;
        if (shown.isEmpty()) return;
        List<Object> all = new ArrayList<>(shown.values());
        shown.clear();
        for (Object label : all) {
            try {
                NativeCameraEvents.call(label, "b");
            } catch (Throwable t) {
                Log.w(tag, "a point stays", t);
            }
        }
    }

    /** What the provider [name] gives. */
    static Object part(Object of, String name) throws ReflectiveOperationException {
        return NativeCameraEvents.call(NativeCameraEvents.declared(of, name).get(of), "a");
    }

    /** What the map (bjzn) has for the pictures of its labels, or null if it is not there yet. */
    static Object pictures(Object map) throws ReflectiveOperationException {
        Object drawn = NativeCameraEvents.call(map, "c");
        return drawn == null ? null : NativeCameraEvents.get(drawn, "F");
    }
}
