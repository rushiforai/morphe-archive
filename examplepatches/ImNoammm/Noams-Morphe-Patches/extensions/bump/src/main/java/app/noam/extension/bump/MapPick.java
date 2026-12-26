package app.noam.extension.bump;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * With "Fake my location" on, holding a spot on Bump's map asks whether to put your location there. Bump
 * itself does nothing on a long press of the map, so this listener is the only one.
 */
public final class MapPick {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Object> OURS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    // The map's Compose wrapper can be rebuilt (on recomposition, for instance) while the delegate underneath
    // stays the same. Without this, each rebuild would register another listener on the same delegate, so one
    // real long press would show the question several times. Keyed by identity: a delegate's own equals() is
    // not something this can rely on.
    private static final Set<Integer> ATTACHED = Collections.synchronizedSet(new HashSet<>());
    private static final Pattern LAT_LNG = Pattern.compile("\\(\\s*(-?[\\d.]+)\\s*,\\s*(-?[\\d.]+)\\s*\\)");

    private MapPick() {
    }

    /** The patch puts the class of the map's long-press listener here. */
    static String listenerClass() {
        return "";
    }

    /** The patch puts the name of the map's method that takes that listener here. */
    static String setterName() {
        return "";
    }

    /** A map was made: give it a long-press listener, unless its delegate already has ours. */
    public static void attach(Object map, Object delegate) {
        if (!ATTACHED.add(System.identityHashCode(delegate))) return;
        try {
            Class<?> type = Class.forName(listenerClass(), true, MapPick.class.getClassLoader());
            Constructor<?> make = type.getDeclaredConstructors()[0];
            make.setAccessible(true);
            Object listener = make.newInstance(map, null);
            OURS.add(listener);
            for (Method method : delegate.getClass().getMethods()) {
                if (method.getName().equals(setterName()) && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0].isInstance(listener)) {
                    method.invoke(delegate, listener);
                    return;
                }
            }
        } catch (Throwable ignored) {
            // A map without the question is better than a crash.
            ATTACHED.remove(System.identityHashCode(delegate));
        }
    }

    /**
     * A long press on the map, with the spot as Google's LatLng. Returns the spot for a listener of Bump's
     * own to handle, or null when the listener is ours.
     */
    public static Object longPress(Object listener, Object latLng) {
        if (!OURS.contains(listener)) return latLng;
        Matcher match = LAT_LNG.matcher(String.valueOf(latLng));
        if (match.find()) longPress(Double.parseDouble(match.group(1)), Double.parseDouble(match.group(2)));
        return null;
    }

    /** A long press at this spot, on Google's map or on the free one. */
    static void longPress(double latitude, double longitude) {
        if (!Utils.getBoolean(FakeLocation.KEY, false)) return;
        String spot = String.format(Locale.US, "%.6f, %.6f", latitude, longitude);
        MAIN.post(() -> ask(spot));
    }

    private static void ask(String spot) {
        Activity activity = Utils.resumedActivity();
        if (activity == null || activity.isFinishing()) return;
        Runnable moveHere = () -> FakeLocation.moveTo(spot);
        if (FakeLocation.faking()) {
            Ui.ask(activity, "Move here?", "Friends will see you at this spot instead.",
                    "Move me here", moveHere,
                    "Back to my real location", (Runnable) FakeLocation::backToReal,
                    "Cancel", null);
        } else {
            Ui.ask(activity, "Move here?", "Friends will see you at this spot instead of where you are.",
                    "Move me here", moveHere,
                    "Cancel", null);
        }
    }
}
