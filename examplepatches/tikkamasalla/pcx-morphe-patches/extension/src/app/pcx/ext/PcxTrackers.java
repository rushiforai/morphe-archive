package app.pcx.ext;

/**
 * AppsFlyer calls of MainActivity, routed here by the Disable trackers patch: while the Block trackers switch is on they do nothing (as
 * before), with it off they make the original call (start(Context), subscribeForDeepLink(DeepLinkListener)) by reflection.
 */
public final class PcxTrackers {
    private PcxTrackers() {}

    private static void call(Object lib, String name, Object arg) {
        if (PcxPrefs.trackers() || lib == null) return;
        try {
            for (java.lang.reflect.Method m : lib.getClass().getMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == 1 && m.getParameterTypes()[0].isInstance(arg)) {
                    m.invoke(lib, arg);
                    return;
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("PCXSETTINGS", "tracker call " + name, t);
        }
    }

    public static void afStart(Object lib, Object context) { call(lib, "start", context); }

    public static void afSubscribe(Object lib, Object listener) { call(lib, "subscribeForDeepLink", listener); }
}
