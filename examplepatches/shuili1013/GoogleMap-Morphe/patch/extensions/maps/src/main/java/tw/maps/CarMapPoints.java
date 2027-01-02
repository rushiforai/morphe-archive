package tw.maps;

import android.content.Context;
import android.util.Log;
import java.lang.ref.WeakReference;

/**
 * The points on the car's map while nothing is navigated, if cruising in the car is switched on in Pamogug. Maps has a
 * place for cameras there without navigation (tzj), which is told when the map comes and goes, but is empty (tzi).
 */
public final class CarMapPoints extends MapPoints {
    private static final String TAG = "CarMapPoints";
    /** The map is tilted there and shows more of what is ahead than its middle and zoom say. */
    private static final float AHEAD = 1.6f;
    private static CarMapPoints points;

    /** What hands out the parts of the map: of the car's screen (nvu) and of the app (nht). */
    private WeakReference<Object> parts = new WeakReference<>(null), app = new WeakReference<>(null);
    /** The place for cameras that was told last. */
    private WeakReference<Object> place = new WeakReference<>(null);

    private CarMapPoints() { super(TAG, NativeCameraUi.CAR_SIZE, AHEAD); }

    /** The car's screen is being made, with all it is made of ([parts] and [common]). On the main thread. */
    public static void made(Object parts, Object common) {
        try {
            if (points == null) points = new CarMapPoints();
            points.stop();
            points.forget();
            points.parts = new WeakReference<>(parts); points.app = new WeakReference<>(common);
        } catch (Throwable t) {
            Log.w(TAG, "not followed", t);
        }
    }

    /** The map can be seen from now on, as the [place] for cameras is told. */
    public static void seen(Object place) {
        try {
            if (points == null) return;
            points.place = new WeakReference<>(place);
            points.start();
        } catch (Throwable t) {
            Log.w(TAG, "not begun", t);
        }
    }

    /** The map is gone. If another screen has come in its place already, that one stays. */
    public static void gone(Object place) {
        try {
            if (points == null || points.place.get() != place) return;
            points.stop();
            points.clear();
        } catch (Throwable t) {
            Log.w(TAG, "not ended", t);
        }
    }

    @Override Context screen() {
        Object of = parts.get();
        try {
            return of == null ? null : (Context) part(of, "h");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override boolean wanted(Context screen) { return ManagerSettings.cruiseInCar(screen); }

    /** The car decides (apbp). */
    @Override boolean night(Context screen) throws ReflectiveOperationException {
        return (boolean) NativeCameraEvents.call(part(parts.get(), "d"), "l");
    }

    @Override Object camera() throws ReflectiveOperationException { return NativeCameraEvents.call(part(parts.get(), "z"), "d"); }

    @Override Object maker(Context screen, boolean dark) throws ReflectiveOperationException {
        Object common = app.get(), of = parts.get();
        if (common == null) return null;
        Object pictures = pictures(part(of, "D")), labels = part(of, "aq");
        if (pictures == null || labels == null) return null;
        return NativeCameraUi.maker(screen, pictures, labels, dark, true, part(common, "J"), null, part(common, "iR"));
    }

    @Override Object holder() throws ReflectiveOperationException { return part(parts.get(), "S"); }
}
