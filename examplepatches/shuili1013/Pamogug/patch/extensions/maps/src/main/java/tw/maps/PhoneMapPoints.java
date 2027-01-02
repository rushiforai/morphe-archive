package tw.maps;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import java.lang.ref.WeakReference;

/** The points on the phone's map while nothing is navigated, if that is switched on in Pamogug. */
public final class PhoneMapPoints extends MapPoints {
    private static final String TAG = "PhoneMapPoints";
    private static PhoneMapPoints points;
    private static boolean registered;

    /** What hands out the parts of the map: of the screen (ndg) and of the app (nht). */
    private WeakReference<Object> parts = new WeakReference<>(null), app = new WeakReference<>(null);
    private WeakReference<Activity> activity = new WeakReference<>(null);

    private PhoneMapPoints() { super(TAG, 1, 1); }

    /** A screen of Maps [of] is being made, with all it is made of ([parts] and [common], and an[other] of which nothing is needed). On the main thread. */
    public static void made(Object parts, Object common, Object other, Activity of) {
        try {
            // Others of its screens have no map of their own.
            if (!of.getClass().getName().equals("com.google.android.maps.MapsActivity")) return;
            if (points == null) points = new PhoneMapPoints();
            points.parts = new WeakReference<>(parts); points.app = new WeakReference<>(common); points.activity = new WeakReference<>(of);
            points.forget();
            if (registered) return;
            Application whole = of.getApplication();
            if (whole == null) return;
            registered = true;
            whole.registerActivityLifecycleCallbacks(points.new Seen());
        } catch (Throwable t) {
            Log.w(TAG, "not followed", t);
        }
    }

    private final class Seen implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityResumed(Activity a) { if (a == activity.get()) { start(); PhoneCruise.open(a, true); } }
        @Override public void onActivityPaused(Activity a) { if (a == activity.get()) { stop(); PhoneCruise.open(a, false); } }
        @Override public void onActivityDestroyed(Activity a) { if (a == activity.get()) { stop(); forget(); } }
        @Override public void onActivityCreated(Activity a, Bundle state) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
    }

    @Override Context screen() { return parts.get() == null ? null : activity.get(); }

    @Override boolean wanted(Context screen) { return ManagerSettings.cruiseOnPhone(screen); }

    @Override boolean night(Context screen) {
        return (screen.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** As Maps asks itself (aqft.a). */
    @Override Object camera() throws ReflectiveOperationException {
        Object at = NativeCameraEvents.call(part(parts.get(), "aa"), "a");
        return at != null ? at : NativeCameraEvents.call(part(parts.get(), "J"), "d");
    }

    @Override Object maker(Context screen, boolean dark) throws ReflectiveOperationException {
        Object common = app.get(), of = parts.get();
        if (common == null) return null;
        // Not straight from bkhv: this one also has the labels placed (ltf.u), which on the plain map nothing else asks for.
        Object pictures = pictures(part(of, "ah")), labels = part(of, "lD");
        if (pictures == null || labels == null) return null;
        return NativeCameraUi.maker(screen, pictures, labels, false, false, part(common, "J"), part(common, "f"), part(common, "iR"));
    }

    @Override Object holder() throws ReflectiveOperationException { return part(parts.get(), "kW"); }
}
